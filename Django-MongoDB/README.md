# ExamHub — Python / Django / MongoDB

Independent implementation alongside the original Java application.

## Private browser demo (GitHub Codespaces)

[![Open Live Demo in Codespaces](https://img.shields.io/badge/Open%20Live%20Demo-Codespaces-0969da?logo=github)](https://github.com/codespaces/new?repo=1350502880&ref=main)

1. Click the button and create a codespace on the main branch (GitHub sign-in and available Codespaces allowance required).
2. Wait for initial setup to finish. MongoDB and Django start automatically; no Atlas account or local installation is needed.
3. Open port 8000 from the **Ports** tab if the browser does not open automatically. Keep its visibility **Private**.
4. Admin demo login: **admin@example.test** / **ExamHubDemo123!**. These are disposable demo credentials, not production credentials. Register a student account yourself, or use **student@example.test** / **ExamHubStudent123!**.
5. A sample published exam is included. Try the student exam, then sign in as admin to view the results.

If the server stops, run `bash .devcontainer/start.sh` from the repository root. Data persists in the codespace MongoDB volume until the codespace/volume is deleted. Do not use real student data or make the port public. Codespaces usage may incur charges beyond your allowance.

Local demo: http://127.0.0.1:8000/ (after setup). No public Django deployment is required.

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

## MCA project edition — redesigned interface

- Responsive landing page and role-specific workspace with four color themes.
- Admin: live counts, searchable exam and student records, question editing, subject and description fields, performance summary and CSV export.
- Student: exam instructions, available/resume/completed states, personal results and score indicators.
- Exam: one-question navigation, question palette, review markers, server autosave and countdown. On expiry, the most recent successfully saved answers are scored; finalization happens when a relevant page is next accessed.
- Both roles can change their password from Account settings. Existing MongoDB records are retained; new exam fields are optional.

## Workflow
Admin creates a draft exam, adds four-option MCQs, then publishes. Students register separately, start/resume an exam, and submit once. Admin sees all students and scores, and can disable student accounts. Students see only their own scores. Questions are snapshotted when an attempt starts. Deadlines are stored in MongoDB and checked on the server; expired attempts are scored from the latest server-saved answers. The browser also attempts final submission at the countdown boundary. This is an educational prototype, not a high-stakes exam platform.

## Render deployment
Create a **new** Docker web service, connect this repository, set root directory to Django-MongoDB, and health check path to /health/. Set DEBUG=False, SECRET_KEY (random, at least 32 characters), MONGODB_URI (Atlas URI), and MONGODB_DATABASE. Set ALLOWED_HOSTS if using a custom domain. Configure Atlas network access for the hosting service. Create the administrator using python create_admin.py from an environment connected to the same database. Never commit credentials. Once deployed and verified, replace the hosted demo status above with the actual service URL.

## Verification status
The redesigned source is provided; test the new interface and workflow against your running MongoDB before demonstrating it. For production add rate limiting, account verification, server-side session revocation, monitoring, backups and comprehensive tests.
