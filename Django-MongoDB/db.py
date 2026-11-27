import os
from functools import lru_cache
from pymongo import MongoClient
@lru_cache(maxsize=1)
def database():
    client = MongoClient(os.getenv('MONGODB_URI','mongodb://127.0.0.1:27017/'), serverSelectionTimeoutMS=5000, tz_aware=True)
    client.admin.command('ping')
    db = client[os.getenv('MONGODB_DATABASE','examhub_django')]
    db.users.create_index('email', unique=True)
    db.attempts.create_index([('student_id',1),('exam_id',1)], unique=True)
    return db
