from datetime import datetime, timedelta, timezone
from functools import wraps
from bson import ObjectId
from pymongo.errors import DuplicateKeyError, PyMongoError
from django.contrib.auth.hashers import make_password, check_password
from django.core.validators import validate_email
from django.core.exceptions import ValidationError
from django.http import HttpResponse, Http404, HttpResponseForbidden, JsonResponse
from django.shortcuts import render, redirect
from django.views.decorators.http import require_POST
from db import database

def now(): return datetime.now(timezone.utc)
def ident(s):
    if not ObjectId.is_valid(s): raise Http404()
    return ObjectId(s)
def rows(cursor):
    return [dict(x,id=str(x['_id'])) for x in cursor]
def page(request, section, **data):
    return render(request,'page.html',dict(section=section,account=getattr(request,'account',None),**data))

def percentage(score,total):
    return round(100*score/total) if total else 0

def result_rows(cursor):
    data=rows(cursor)
    for r in data:
        r['percent']=percentage(r['score'],r['total'])
    return data

def average(results):
    return round(sum(r['percent'] for r in results)/len(results)) if results else None

def score_answers(questions,answers):
    return sum(str(answers.get(q['id'],''))==str(q['answer']) for q in questions)

def finalize_expired(db,query=None):
    cutoff=now()
    filters=dict(query or {},status='started',deadline={'$lte':cutoff})
    for attempt in db.attempts.find(filters):
        answers=attempt.get('answers',{})
        db.attempts.update_one({'_id':attempt['_id'],'status':'started','deadline':{'$lte':cutoff}},
            {'$set':{'status':'submitted','score':score_answers(attempt['questions'],answers),'total':len(attempt['questions']),'submitted_at':cutoff}})

def exam_details(post):
    title=post.get('title','').strip()
    duration=int(post.get('duration',''))
    if not title or len(title)>120 or not 1<=duration<=180:
        raise ValueError()
    return {'title':title,'duration':duration,'subject':post.get('subject','').strip()[:80],
            'description':post.get('description','').strip()[:1000]}

def question_details(post):
    question=post.get('question','').strip()
    options=[post.get('option'+str(i),'').strip() for i in range(4)]
    answer=post.get('answer','')
    if not question or not all(options) or answer not in ('0','1','2','3'):
        raise ValueError()
    return {'text':question,'options':options,'answer':int(answer)}

def protected(role):
    def outer(fn):
        @wraps(fn)
        def inner(request,*args,**kwargs):
            uid=request.session.get('uid')
            if not uid: return redirect('/login/'+role+'/')
            user=database().users.find_one({'_id':ident(uid),'role':role,'active':True})
            if not user: return HttpResponseForbidden('Access denied')
            request.account=user
            return fn(request,*args,**kwargs)
        return inner
    return outer
def home(request): return page(request,'home')
def health(request):
    try:
        database().command('ping')
        return HttpResponse('OK')
    except PyMongoError: return HttpResponse('Database unavailable',status=503)
def login(request,role):
    if role not in ('admin','student'): raise Http404()
    error=''
    if request.method=='POST':
        try:
            user=database().users.find_one({'email':request.POST.get('email','').strip().lower(),'role':role,'active':True})
            if user and check_password(request.POST.get('password',''),user['password']):
                request.session.flush()
                request.session['uid']=str(user['_id'])
                request.session['role']=role
                return redirect('/'+role+'/')
            error='Invalid credentials or disabled account.'
        except PyMongoError: error='MongoDB is unavailable. Check configuration.'
    return page(request,'login',role=role,error=error)
def register(request):
    error=''
    if request.method=='POST':
        email=request.POST.get('email','').strip().lower()
        name=request.POST.get('name','').strip()
        password=request.POST.get('password','')
        try:
            validate_email(email)
            if not name or len(password)<8: raise ValidationError('Name and 8-character password required.')
            database().users.insert_one({'email':email,'name':name,'password':make_password(password),'role':'student','active':True})
            return redirect('/login/student/')
        except ValidationError: error='Enter a valid name, email and password of at least 8 characters.'
        except DuplicateKeyError: error='Email already registered.'
        except PyMongoError: error='Database unavailable.'
    return page(request,'register',error=error)
@require_POST
def logout(request):
    request.session.flush()
    return redirect('/')
@protected('admin')
def admin(request):
    db=database()
    error=''
    if request.method=='POST':
        action=request.POST.get('action')
        if action=='create':
            try:
                db.exams.insert_one(dict(exam_details(request.POST),active=False,questions=[],created_at=now()))
                return redirect('/admin/#exams')
            except ValueError: error='Provide a title and a duration of 1–180 minutes.'
        elif action=='toggle':
            uid=ident(request.POST.get('student',''))
            student=db.users.find_one({'_id':uid,'role':'student'})
            if student: db.users.update_one({'_id':uid},{'$set':{'active':not student['active']}})
            return redirect('/admin/#students')
    finalize_expired(db)
    students=rows(db.users.find({'role':'student'},{'password':0}).sort('name',1))
    exams=rows(db.exams.find().sort('title',1))
    results=result_rows(db.attempts.find({'status':'submitted'},{'questions':0,'answers':0}).sort('submitted_at',-1))
    return page(request,'admin',error=error,students=students,exams=exams,results=results,
        published=sum(bool(e['active']) for e in exams),active_students=sum(bool(s['active']) for s in students),
        avg=average(results),in_progress=db.attempts.count_documents({'status':'started'}))

@protected('admin')
def edit_exam(request,eid):
    db=database()
    exam=db.exams.find_one({'_id':ident(eid)})
    if not exam: raise Http404()
    error=''
    if request.method=='POST':
        action=request.POST.get('action')
        if action=='publish':
            if exam['questions']: db.exams.update_one({'_id':exam['_id']},{'$set':{'active':not exam['active']}})
            else: error='Add at least one question before publishing.'
        elif exam['active']: error='Unpublish the exam before making changes.'
        elif action=='details':
            try: db.exams.update_one({'_id':exam['_id'],'active':False},{'$set':exam_details(request.POST)})
            except ValueError: error='Provide a title and a duration of 1–180 minutes.'
        elif action in ('add','update'):
            try:
                q=question_details(request.POST)
                if action=='add':
                    db.exams.update_one({'_id':exam['_id'],'active':False},{'$push':{'questions':dict(q,id=str(ObjectId()))}})
                else:
                    qid=request.POST.get('qid','')
                    db.exams.update_one({'_id':exam['_id'],'active':False,'questions.id':qid},{'$set':{'questions.$':dict(q,id=qid)}})
            except ValueError: error='Complete the question, all four options and the answer key.'
        elif action=='delete':
            db.exams.update_one({'_id':exam['_id'],'active':False},{'$pull':{'questions':{'id':request.POST.get('qid')}}})
        if not error: return redirect('/admin/exam/'+eid+'/')
    return page(request,'edit',exam=dict(exam,id=eid),error=error)

@protected('student')
def student(request):
    db=database()
    uid=str(request.account['_id'])
    finalize_expired(db,{'student_id':uid})
    attempts=rows(db.attempts.find({'student_id':uid},{'questions.answer':0,'answers':0}))
    by_exam={a['exam_id']:a for a in attempts}
    exams=rows(db.exams.find({'active':True}).sort('title',1))
    for e in exams:
        e['state']=by_exam.get(e['id'],{}).get('status','available')
        e['question_count']=len(e['questions'])
    available_ids={e['id'] for e in exams}
    for a in attempts:
        if a['status']=='started' and a['exam_id'] not in available_ids:
            exams.append({'id':a['exam_id'],'title':a['title'],'subject':'In progress','duration':a.get('duration',None),'state':'started','question_count':len(a['questions'])})
    results=result_rows(db.attempts.find({'student_id':uid,'status':'submitted'},{'questions':0,'answers':0}).sort('submitted_at',-1))
    return page(request,'student',exams=exams,results=results,avg=average(results),
        available=sum(e['state']=='available' for e in exams),in_progress=sum(e['state']=='started' for e in exams))

@protected('student')
def exam(request,eid):
    db=database()
    eid=str(ident(eid))
    uid=str(request.account['_id'])
    key={'student_id':uid,'exam_id':eid}
    attempt=db.attempts.find_one(key)
    if not attempt:
        source=db.exams.find_one({'_id':ident(eid),'active':True})
        if not source or not source['questions']: raise Http404()
        if request.method!='POST':
            return page(request,'instructions',exam=dict(source,id=eid))
        if request.POST.get('action')!='start': return HttpResponseForbidden('Start the exam first.')
        attempt=dict(key,student_name=request.account['name'],student_email=request.account['email'],title=source['title'],duration=source['duration'],questions=source['questions'],answers={},deadline=now()+timedelta(minutes=source['duration']),status='started')
        try: db.attempts.insert_one(attempt)
        except DuplicateKeyError: attempt=db.attempts.find_one(key)
        return redirect('/student/exam/'+eid+'/')
    if attempt['status']=='submitted':
        if request.method=='POST' and request.POST.get('action')=='save': return JsonResponse({'status':'submitted'},status=409)
        return redirect('/student/#results')
    cutoff=now()
    if cutoff>=attempt['deadline']:
        finalize_expired(db,key)
        if request.method=='POST' and request.POST.get('action')=='save': return JsonResponse({'status':'expired'},status=409)
        return redirect('/student/#results')
    if request.method=='POST':
        action=request.POST.get('action')
        if action=='start': return redirect('/student/exam/'+eid+'/')
        answers={q['id']:request.POST['q_'+q['id']] for q in attempt['questions'] if request.POST.get('q_'+q['id']) in ('0','1','2','3')}
        if action=='save':
            result=db.attempts.update_one(dict(key,status='started',deadline={'$gt':cutoff}),{'$set':{'answers':answers}})
            return JsonResponse({'status':'saved' if result.matched_count else 'closed'},status=200 if result.matched_count else 409)
        db.attempts.update_one(dict(key,status='started',deadline={'$gt':cutoff}),{'$set':{'answers':answers,'status':'submitted','score':score_answers(attempt['questions'],answers),'total':len(attempt['questions']),'submitted_at':cutoff}})
        return redirect('/student/#results')
    questions=[{'id':q['id'],'text':q['text'],'options':q['options'],'selected':str(attempt.get('answers',{}).get(q['id'],''))} for q in attempt['questions']]
    return page(request,'exam',title=attempt['title'],questions=questions,seconds=max(0,int((attempt['deadline']-now()).total_seconds())),exam_id=eid)

def change_password(request):
    role=request.session.get('role')
    if role not in ('admin','student'): return redirect('/')
    return password_for_role(role)(request)

def password_for_role(role):
    @protected(role)
    def handler(request):
        error=''
        if request.method=='POST':
            current=request.POST.get('current','')
            new=request.POST.get('new','')
            if not check_password(current,request.account['password']): error='Current password is incorrect.'
            elif len(new)<12: error='Use at least 12 characters.'
            elif new!=request.POST.get('confirm',''): error='New passwords do not match.'
            else:
                database().users.update_one({'_id':request.account['_id']},{'$set':{'password':make_password(new)}})
                request.session.flush()
                return redirect('/login/'+role+'/?changed=1')
        return page(request,'password',error=error)
    return handler
