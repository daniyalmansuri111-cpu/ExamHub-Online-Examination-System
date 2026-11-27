# ExamHub — Online Examination System

<img src="Django-MongoDB/static/images/logo.png" alt="ExamHub logo" width="100">

ExamHub is an academic assessment platform for creating examinations, managing students, conducting timed online tests and automatically evaluating results. The repository contains two independent implementations: **Django + MongoDB (MCA project edition)** and **Spring Boot + MySQL (original edition)**.

## Live Demo

| Edition | Open demo |
| --- | --- |
| Django + MongoDB | [![Open in GitHub Codespaces](https://github.com/codespaces/badge.svg)](https://github.com/codespaces/new?repo=1350502880&ref=main) |
| Spring Boot + MySQL | [Open Render demo](https://examhub-z0u5.onrender.com/) |

For the Django demo, create a Codespace and open forwarded port **8000** after startup. Keep the port private. Demo accounts and a sample exam are included; see the [Django guide](Django-MongoDB/README.md#live-demo). GitHub sign-in and Codespaces allowance are required. The Render link is for the Java edition and depends on its hosting service being available.

## Key Features — Django Edition

| Administrator | Student |
| --- | --- |
| Manage students and account access | Register and sign in |
| Create, edit and publish exams | Browse exams and read instructions |
| Build and edit MCQ question banks | Take timed exams with answer autosave |
| View analytics and export CSV reports | Review personal scores and results |

Four responsive themes, animated illustrations, role-based access, hashed passwords and automatic MCQ evaluation.

## Technology Stack

| Edition | Backend | Database | Frontend |
| --- | --- | --- | --- |
| Django | Python, Django, PyMongo | MongoDB / Atlas | HTML, CSS, JavaScript |
| Java | Java 17, Spring Boot, Spring Security, JPA | MySQL | Thymeleaf, HTML, CSS, JavaScript |

## Repository Structure

```text
ExamHub-Online-Examination-System/
├── Django-MongoDB/       # MCA project edition
│   ├── templates/       # User interface and themes
│   ├── static/          # Website logo
│   ├── assets/          # Background artwork
│   ├── views.py         # Application workflow
│   ├── db.py            # MongoDB integration
│   └── README.md        # Django setup guide
├── .devcontainer/      # Private browser demo
├── src/                # Original Java edition
└── pom.xml             # Maven configuration
```

## Run Locally

- **Django edition:** Follow the [Django setup guide](Django-MongoDB/README.md#run-locally-windows).
- **Java edition:** Install Java 17, create a MySQL database named `examhub`, and configure database credentials in `src/main/resources/application.properties`. From the repository root, run `.\mvnw.cmd spring-boot:run` on Windows and open [localhost:8080](http://localhost:8080/).

## Author

**Daniyal Pinjari** · [GitHub](https://github.com/daniyalmansuri111-cpu)
