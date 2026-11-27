from datetime import datetime, timedelta, timezone
from functools import wraps
from bson import ObjectId
from pymongo.errors import DuplicateKeyError, PyMongoError
from django.contrib.auth.hashers import make_password, check_password
from django.core.validators import validate_email
from django.core.exceptions import ValidationError
from django.http import HttpResponse, Http404, HttpResponseForbidden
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
    return render(request,'page.html',dict(section=section,**data))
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
            title=request.POST.get('title','').strip()
            try:
                duration=int(request.POST.get('duration',''))
                if not title or not 1<=duration<=180: raise ValueError()
                db.exams.insert_one({'title':title,'duration':duration,'active':False,'questions':[]})
                return redirect('/admin/')
            except ValueError: error='Provide title and duration of 1–180 minutes.'
        elif action=='toggle':
            uid=ident(request.POST.get('student',''))
            student=db.users.find_one({'_id':uid,'role':'student'})
            if student: db.users.update_one({'_id':uid},{'$set':{'active':not student['active']}})
            return redirect('/admin/')
    return page(request,'admin',error=error,students=rows(db.users.find({'role':'student'},{'password':0})),exams=rows(db.exams.find()),results=rows(db.attempts.find({'status':'submitted'}).sort('submitted_at',-1)))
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
            else: error='Add questions first.'
        elif exam['active']: error='Unpublish the exam before changing questions.'
        elif action=='add':
            question=request.POST.get('question','').strip()
            options=[request.POST.get('option'+str(i),'').strip() for i in range(4)]
            answer=request.POST.get('answer','')
            if question and all(options) and answer in ('0','1','2','3'):
                db.exams.update_one({'_id':exam['_id'],'active':False},{'$push':{'questions':{'id':str(ObjectId()),'text':question,'options':options,'answer':int(answer)}}})
            else: error='Complete every field.'
        elif action=='delete':
            db.exams.update_one({'_id':exam['_id'],'active':False},{'$pull':{'questions':{'id':request.POST.get('qid')}}})
        if not error: return redirect('/admin/exam/'+eid+'/')
    return page(request,'edit',exam=dict(exam,id=eid),error=error)
@protected('student')
def student(request):
    db=database()
    uid=str(request.account['_id'])
    return page(request,'student',exams=rows(db.exams.find({'active':True},{'questions':0})),results=rows(db.attempts.find({'student_id':uid,'status':'submitted'}).sort('submitted_at',-1)))
@protected('student')
def exam(request,eid):
    db=database()
    uid=str(request.account['_id'])
    key={'student_id':uid,'exam_id':eid}
    attempt=db.attempts.find_one(key)
    if not attempt:
        source=db.exams.find_one({'_id':ident(eid),'active':True})
        if not source or not source['questions']: raise Http404()
        if request.method=='POST': return HttpResponseForbidden('Start the exam first.')
        attempt=dict(key,student_name=request.account['name'],student_email=request.account['email'],title=source['title'],questions=source['questions'],deadline=now()+timedelta(minutes=source['duration']),status='started')
        try: db.attempts.insert_one(attempt)
        except DuplicateKeyError: attempt=db.attempts.find_one(key)
    if attempt['status']=='submitted': return redirect('/student/')
    expired=now()>attempt['deadline']
    if request.method=='POST' or expired:
        score=sum(request.POST.get('q_'+q['id'])==str(q['answer']) for q in attempt['questions']) if not expired else 0
        db.attempts.update_one(dict(key,status='started'),{'$set':{'status':'submitted','score':score,'total':len(attempt['questions']),'submitted_at':now()}})
        return redirect('/student/')
    questions=[{'id':q['id'],'text':q['text'],'options':q['options']} for q in attempt['questions']]
    return page(request,'exam',title=attempt['title'],questions=questions,seconds=max(0,int((attempt['deadline']-now()).total_seconds())))
