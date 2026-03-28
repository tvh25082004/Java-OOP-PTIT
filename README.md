# OOP-Java-PTIT (LMS Application API)

Welcome to the **OOP-Java-PTIT** repository. This project is a backend RESTful API built with Spring Boot 3, providing a solid foundation for a Learning Management System (LMS). It features robust secure authentication using JWT (JSON Web Tokens), seamless containerization, and automated CI/CD pipelines.

---

## 🏗 System Architecture

The project is structured into functional layers, running smoothly within a containerized Docker environment. It uses GitLab CI to automatically notify a Telegram channel upon every new push to the repository.

```mermaid
graph TD;
    Client([Client / Web App]) --> |HTTP Requests| API[Spring Boot App:8080]
    Dev([Developer]) --> |Git Push| GitLab[GitLab Repository]
    
    subgraph Docker Compose
        API --> |Reads / Writes| DB[(PostgreSQL 15)]
    end
    
    subgraph CI/CD Pipeline
        GitLab --> |Triggers CI| Pipeline[GitLab CI Runner]
        Pipeline --> |Webhook POST| Telegram[Telegram Bot]
    end

    classDef docker fill:#2496ed,stroke:#fff,stroke-width:2px,color:#fff;
    classDef spring fill:#6db33f,stroke:#fff,stroke-width:2px,color:#fff;
    classDef db fill:#336791,stroke:#fff,stroke-width:2px,color:#fff;
    classDef gitlab fill:#fca326,stroke:#fff,stroke-width:2px,color:#fff;
    classDef telegram fill:#26a5e4,stroke:#fff,stroke-width:2px,color:#fff;

    API:::spring
    DB:::db
    GitLab:::gitlab
    Pipeline:::gitlab
    Telegram:::telegram
```

---

## 🚀 Technologies Used

- **Framework**: Java 17 & Spring Boot 3 (Spring Web, Spring Security, Spring Data JPA)
- **Database**: PostgreSQL 15 & Flyway (Database Migrations)
- **Authentication**: JWT (JSON Web Tokens)
- **API Documentation**: Swagger (Springdoc OpenAPI v2)
- **Deployment**: Docker & Docker Compose
- **CI/CD**: GitLab CI/CD with custom Telegram bot notifications

---

## ⚙️ Getting Started

Running this project locally is incredibly simple thanks to Docker Compose. 

### Prerequisites
- Docker & Docker Compose installed on your system.
- Ensure ports `8080` (App) and `5432` (PostgreSQL) are available.

### Start the Application

To spin up the database and the backend application alongside it, simply enter the following command in your terminal:

```bash
docker-compose up --build -d
```

> [!TIP]
> The `--build` flag ensures that any new code changes are compiled into the `app` container. The `-d` flag runs the containers in detached (background) mode.

---

## 📖 API Documentation

We use **Swagger UI** for live, interactive API documentation. 
Once you have started the application using Docker, you can view the available endpoints and test them directly from your browser.

**Access Swagger UI:**
👉 [http://localhost:8080/swagger/api/](http://localhost:8080/swagger/api/)

All endpoints that do not involve authentication (like the Auth Controller) are accessible without tokens. Protected endpoints require a valid JWT token which you can authorize via the Swagger interface banner.

---

## 🤖 CI/CD & Telegram Bot Integration

This repository comes with an automated notification pipeline powered by GitLab CI (`.gitlab-ci.yml`). 

Whenever a developer pushes new code (e.g. to the `main` branch), the pipeline will automatically send a stylish notification message via a Telegram Bot to keep the team updated!

**Example Telegram Notification:**
```
🚀 Có code mới được Push lên GitLab!

📌 Repository: oop-java-ptit
🌿 Nhánh: main
👤 Người đẩy code: trần huy
📝 Commit: edc11190 - Fix lỗi gõ sai Token Telegram
🔗 Xem chi tiết
```

---

## 🧩 Modifying the Codebase

- **Data Models**: Add new entities in `src/main/java/com/example/lms/*/entity`.
- **Database Scripts**: Place SQL migration scripts in `src/main/resources/db/migration/`. Flyway will apply them automatically on boot.
- **Environment Variables**: Make sure you have an `.env` file specifying your configured database credentials and `JWT_SECRET`. Docker Compose naturally picks these up to run the services.
