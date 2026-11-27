import os, getpass
os.environ.setdefault('DJANGO_SETTINGS_MODULE','settings')
import django
django.setup()
from django.contrib.auth.hashers import make_password
from django.core.validators import validate_email
from db import database
email = input('Admin email: ').strip().lower()
validate_email(email)
name = input('Admin name: ').strip()
password = getpass.getpass('Password (12+ characters): ')
if not name or len(password) < 12:
    raise SystemExit('Invalid name or short password')
database().users.insert_one({'email':email,'name':name,'password':make_password(password),'role':'admin','active':True})
print('Admin created.')
