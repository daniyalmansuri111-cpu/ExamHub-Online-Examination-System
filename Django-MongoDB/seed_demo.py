"""Seed disposable accounts and a sample exam only in the private demo database."""
import os
import time
os.environ.setdefault('DJANGO_SETTINGS_MODULE', 'settings')
import django
django.setup()
from django.contrib.auth.hashers import make_password
from pymongo.errors import PyMongoError
from bson import ObjectId
from db import database

if os.getenv('MONGODB_DATABASE') != 'examhub_demo' or os.getenv('MONGODB_URI') != 'mongodb://mongo:27017/':
    raise SystemExit('Demo seeding requires the isolated Codespaces MongoDB database.')

for attempt in range(30):
    try:
        db = database()
        break
    except PyMongoError:
        if attempt == 29:
            raise
        time.sleep(2)

for email, name, role, password in [
    ('admin@example.test', 'Demo Administrator', 'admin', 'ExamHubDemo123!'),
    ('student@example.test', 'Demo Student', 'student', 'ExamHubStudent123!'),
]:
    db.users.update_one({'email': email}, {'$setOnInsert': {
        'name': name, 'role': role, 'active': True, 'password': make_password(password)
    }}, upsert=True)

db.exams.update_one({'demo_key': 'intro-v1'}, {'$setOnInsert': {
    'title': 'Introduction to Computing', 'duration': 10, 'active': True,
    'questions': [
        {'id': str(ObjectId()), 'text': 'Which language powers the Django backend?',
         'options': ['Java', 'Python', 'C++', 'HTML'], 'answer': 1},
        {'id': str(ObjectId()), 'text': 'Which database stores ExamHub documents?',
         'options': ['MongoDB', 'CSS', 'Git', 'HTTP'], 'answer': 0},
        {'id': str(ObjectId()), 'text': 'What does CPU stand for?',
         'options': ['Central Processing Unit', 'Computer Power Utility', 'Control Program User', 'Central Print Unit'], 'answer': 0},
    ]
}}, upsert=True)
print('Private demo database ready.')
