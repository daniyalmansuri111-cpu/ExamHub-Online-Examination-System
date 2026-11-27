# 🎓 ExamHub — Online Examination System

ExamHub is a web-based online examination management system built with **Spring Boot**. It allows administrators to create and manage examinations, questions, students, and results, while students can register, take exams, and view their performance.

## Private browser demo (GitHub Codespaces)

[![Open Live Demo in Codespaces](https://img.shields.io/badge/Open%20Live%20Demo-Codespaces-0969da?logo=github)](https://github.com/codespaces/new?repo=1350502880&ref=main)

1. Click the button and create a codespace on the main branch (GitHub sign-in and available Codespaces allowance required).
2. Wait for initial setup to finish. MongoDB and Django start automatically; no Atlas account or local installation is needed.
3. Open port 8000 from the **Ports** tab if the browser does not open automatically. Keep its visibility **Private**.
4. Admin demo login: **admin@example.test** / **ExamHubDemo123!**. These are disposable demo credentials, not production credentials. Register a student account yourself, or use **student@example.test** / **ExamHubStudent123!**.
5. A sample published exam is included. Try the student exam, then sign in as admin to view the results.

If the server stops, run `bash .devcontainer/start.sh` from the repository root. Data persists in the codespace MongoDB volume until the codespace/volume is deleted. Do not use real student data or make the port public. Codespaces usage may incur charges beyond your allowance.

## 🌐 Original Java Live Demo

🚀 **[Open ExamHub Live Demo](https://examhub-z0u5.onrender.com/)**

> ⚠️ ExamHub is a Spring Boot + MySQL application. The live URL requires the Render service and its database to be running; GitHub Pages cannot host this backend application directly.

## ✨ Features

### 👨‍💼 Admin
- Admin authentication and authorization
- Admin dashboard
- Create and manage exams
- Edit exam details
- Add, edit, and delete questions
- Manage multiple-choice answer options
- Manage exam categories
- View registered students
- View exam results and student performance
- Publish and manage examinations

### 👨‍🎓 Student
- Student registration and login
- Student dashboard
- View available examinations
- View exam instructions
- Take online examinations
- Navigate between questions
- Submit examinations
- Automatic evaluation
- View scores and results
- View performance details

## 🛠️ Technologies Used

- **Java 17**
- **Spring Boot**
- **Spring Security**
- **Spring Data JPA**
- **Hibernate**
- **MySQL**
- **Thymeleaf**
- **HTML5**
- **CSS3**
- **JavaScript**
- **Bootstrap Icons**
- **Maven**
- **Docker**
- **Render**
- **Aiven MySQL**

## 🔐 Security

- Spring Security authentication
- Role-based authorization
- Separate Admin and Student access
- BCrypt password encryption
- Protected admin and student routes

## 🚀 Run Locally

### 1. Clone the repository

```bash
git clone https://github.com/daniyalmansuri111-cpu/ExamHub-Online-Examination-System.git
cd ExamHub-Online-Examination-System
```

### 2. Configure MySQL

Create a MySQL database named:

```text
examhub
```

Update your database credentials in:

```text
src/main/resources/application.properties
```

Example:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/examhub
spring.datasource.username=root
spring.datasource.password=your_password
```

### 3. Run the application

Using Maven Wrapper on Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Or build the project:

```powershell
.\mvnw.cmd clean package
```

### 4. Open in browser

```text
http://localhost:8080
```

## 📌 Project Status

✅ Spring Boot application  
✅ MySQL database integration  
✅ Authentication and authorization  
✅ Admin and Student modules  
✅ Online examination functionality  
✅ Automatic result evaluation  
✅ Docker configuration  
✅ Render deployment configuration  

## 👨‍💻 Author

**Daniyal Pinjari**

GitHub: https://github.com/daniyalmansuri111-cpu

⭐ If you like this project, consider giving it a star on GitHub.

## Python / Django / MongoDB edition

See [Django-MongoDB](Django-MongoDB/README.md) for the independent Python implementation, setup and hosting instructions. The existing live demo above is for the Java edition; the Django edition is available through the private Codespaces demo above.
