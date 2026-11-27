# ExamHub — Python / Django / MongoDB

Independent implementation alongside the original Java application.

## Demo
Local demo: http://127.0.0.1:8000/ (after setup).
Hosted Django demo: not deployed yet. The repository's original Render URL is for the Java version, not this application.

## Windows setup
Install Python 3.11+ and MongoDB Community Server, or obtain a MongoDB Atlas connection string. Open this folder in VS Code and run:
```powershell
python -m venv venv
.\venv\Scripts\Activate.ps1
python -m pip install -r requirements.txt
Copy-Item .env.example .env
```
Edit .env with your MongoDB URI and a random secret. Generate one using python -c "import secrets; print(secrets.token_urlsafe(48))".
Ensure MongoDB is running, then:
```powershell
python create_admin.py
python manage.py check
python manage.py runserver
```
Open http://127.0.0.1:8000/ and use the admin credentials you created. No Django migrations are required: PyMongo handles application data and Django uses signed-cookie sessions.

## Workflow
Admin creates a draft exam, adds four-option MCQs, then publishes. Students register separately, start/resume an exam, and submit once. Admin sees all students and scores, and can disable student accounts. Students see only their own scores. Questions are snapshotted when an attempt starts. Deadlines are stored in MongoDB and checked on the server; expired submissions receive zero. The browser auto-submits at the countdown boundary, but network delay can cause expiry. This is an educational prototype, not a high-stakes exam platform.

## Render deployment
Create a **new** Docker web service, connect this repository, set root directory to Django-MongoDB, and health check path to /health/. Set DEBUG=False, SECRET_KEY (random, at least 32 characters), MONGODB_URI (Atlas URI), and MONGODB_DATABASE. Set ALLOWED_HOSTS if using a custom domain. Configure Atlas network access for the hosting service. Create the administrator using python create_admin.py from an environment connected to the same database. Never commit credentials. Once deployed and verified, replace the hosted demo status above with the actual service URL.

## Verification status
Source implementation provided; runtime and hosted deployment have not yet been verified. For production add rate limiting, account verification, server-side session revocation, monitoring, backups and comprehensive tests.
