# ExamHub — Django & MongoDB

<img src="static/images/logo.png" alt="ExamHub logo" width="100">

A responsive online examination management system developed as an **MCA First Year academic project**. Built with Python, Django and MongoDB, with separate administrator and student portals.

## Live Demo

[![Open in GitHub Codespaces](https://github.com/codespaces/badge.svg)](https://github.com/codespaces/new?repo=1350502880&ref=main)

1. Create a Codespace on the main branch.
2. After automatic setup, open port **8000** in the Ports tab. Keep visibility private.
3. Sign in using a disposable demo account:

| Role | Email | Demo password |
| --- | --- | --- |
| Admin | `admin@example.test` | `ExamHubDemo123!` |
| Student | `student@example.test` | `ExamHubStudent123!` |

A sample examination is included. These accounts apply only to the isolated Codespaces database. GitHub sign-in and Codespaces allowance are required. If startup stops, run `bash .devcontainer/start.sh` from the repository root.

Local demo: [http://127.0.0.1:8000/](http://127.0.0.1:8000/) (after starting the local server).

## Features

| Admin portal | Student portal |
| --- | --- |
| Dashboard with real database statistics | Exam library and personal dashboard |
| Student directory and account access controls | Registration and login |
| Exam creation, editing and publishing | Instructions, timed MCQs and question navigation |
| Question bank and answer keys | Review flags, answer autosave and progress tracking |
| Performance charts and CSV reports | Automatic marks and result history |

Both portals support four color themes, responsive layouts and password changes.

## Technology Stack

- **Backend:** Python, Django 5.2+
- **Database:** MongoDB / Atlas via PyMongo
- **Frontend:** HTML, CSS, JavaScript and SVG artwork
- **Authentication:** Role-based access, hashed passwords and signed-cookie sessions
- **Development:** VS Code, GitHub Codespaces and Docker

## Run Locally (Windows)

Prerequisites: Python 3.11+ and a running MongoDB instance or MongoDB Atlas connection string.

From the cloned repository:

```powershell
cd Django-MongoDB
python -m venv venv
Set-ExecutionPolicy -Scope Process -ExecutionPolicy RemoteSigned
.\venv\Scripts\Activate.ps1
python -m pip install -r requirements.txt
Copy-Item .env.example .env
```

Edit `.env`: set a private `SECRET_KEY`, your `MONGODB_URI` and `MONGODB_DATABASE`. Never commit credentials. No Django migrations are needed.

```powershell
python create_admin.py
python manage.py check
python manage.py runserver
```

Open [localhost:8000](http://127.0.0.1:8000/) and sign in with the admin account you created. Existing installations can skip setup and run `git pull origin main`, activate the virtual environment and restart Django.

## Examination Workflow

```mermaid
flowchart LR
    A[Admin creates exam] --> B[Add MCQs]
    B --> C[Publish exam]
    C --> D[Student starts exam]
    D --> E[Save and submit answers]
    E --> F[Automatic evaluation]
    F --> G[Results and analytics]
```

Each attempt uses a snapshot of the questions and a server-side deadline. On expiry, the latest successfully saved answers are scored when a relevant page is accessed.

## Database Collections

| Collection | Purpose |
| --- | --- |
| `users` | Admin and student accounts |
| `exams` | Examination details and questions |
| `attempts` | Answers, deadlines, marks and submission records |

## Project Notes

Designed for academic demonstrations and local development. Codespaces launch and the latest interface have not been independently end-to-end verified. A public production deployment would require additional security and operational testing.

## Author

**Daniyal Pinjari** · [GitHub](https://github.com/daniyalmansuri111-cpu)
