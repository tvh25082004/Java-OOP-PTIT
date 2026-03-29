# OOP-Java-PTIT (LMS Application API)

Welcome to the **OOP-Java-PTIT** repository. This project is a backend RESTful API built with Spring Boot 3, providing a solid foundation for a Learning Management System (LMS). It features robust secure authentication using JWT (JSON Web Tokens), seamless containerization, and automated CI/CD pipelines.

---

## 🏗 System Architecture & Base Infrastructure

The project is structured into functional layers, running smoothly within a containerized Docker environment. The base infrastructure includes:
- **Spring Boot 3 & Java 17**: The core framework providing enterprise-grade REST APIs and GraphQL.
- **PostgreSQL 15**: Relational database used for robust data storage.
- **Flyway**: Automates database schema migrations to keep the database state synced with code.
- **Spring Security & JWT**: Secures endpoints to ensure that only authorized users perform specific actions.
- **Docker & Docker Compose**: Wraps the entire application and database into easily deployable containers.
- **GitLab CI**: Automatically notifies a Telegram channel upon every new push to the repository.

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

## ✨ Features

### 1. Unified Authentication (Auth)
A dedicated `AuthController` handles REST requests for:
- **User Registration**: Create new user accounts securely with encoded passwords.
- **User Login**: Validates credentials and generates standard JSON Web Tokens (JWT) for subsequent authenticated requests.

### 2. User CRUD & Management
The system provides endpoints to perform full **C**reate, **R**ead, **U**pdate, and **D**elete (CRUD) operations on User entities:
- Admins can query all users, fetch user details, update user profiles natively, and delete accounts.

### 3. GraphQL API integration
For flexible data querying, the system also features a powerful **GraphQL API**.
Instead of hitting multiple REST endpoints, clients can query exactly the data they need.
- **Operations Supported**: `getAllUsers`, `getUserById(id)`, and `me` (retriving current active user context).
- **Extensible**: The graph schema is heavily extensible, making it incredibly flexible to fetch associated lesson/course data in future iterations.

---

## ⚙️ Getting Started

Running this project can be done in two ways: Full Docker mode (Production-like) or Local Development mode (Hot Reload).

### Prerequisites
- Docker & Docker Compose installed on your system.
- Java 17 and Maven (if running locally natively).
- Ensure ports `8080` (App) and `5432` (PostgreSQL) are available.

### Cách 1: Chạy Full Bằng Docker (Dành cho Deploy / Chạy nhanh)
To spin up the database and the backend application alongside it, simply enter the following command in your terminal:

```bash
docker compose up -d
```

> [!TIP]
> The `-d` flag runs the containers in detached (background) mode. Ensure you check `docker compose logs -f` if you wish to see the live boot sequence.

### Cách 2: Chạy Local Development (Dành cho lúc Code tính năng mới)
Để không phải tốn thời gian build lại Docker mỗi khi sửa code, bạn nên chạy code Spring Boot trực tiếp trên máy và chỉ dùng Docker để chạy Database.

1. **Khởi động Database:**
   ```bash
   docker compose up -d db
   ```
2. **Khởi động Spring Boot:**
   - **Xài IDE:** Mở IntelliJ IDEA / Eclipse, tìm tới file `LmsApplication.java` và bấm nút **Run / Debug**.
   - **Xài Terminal:** Chạy lệnh `./mvnw spring-boot:run`
3. **Cập nhật code:**
   Mỗi khi bạn code xong một chức năng mới, chỉ cần ấn nút **Rerun** trên IDE, hệ thống sẽ tự động khởi động lại siêu nhanh thay vì phải chờ Docker Build.

---

## 📖 API Documentation & Links

Once you have started the application using Docker, you can verify it's working and interact with the endpoints directly from your browser:

### 1. Swagger UI (REST API Docs)
We use **Swagger** for live, interactive REST API documentation.
👉 **Access here:** [http://localhost:8080/swagger/api](http://localhost:8080/swagger/api)

All endpoints that do not involve authentication (like Registration/Login) are accessible without tokens. Protected endpoints require a valid JWT token which you can authorize via the "**Authorize**" button in the Swagger interface.

### 2. GraphiQL (GraphQL Interface)
A built-in interactive in-browser GraphQL IDE is available to test your queries/mutations.
👉 **Access here:** [http://localhost:8080/graphiql](http://localhost:8080/graphiql)
You can directly type queries (e.g. `query { getAllUsers { id username } }`) to test the GraphQL layer.

---

## 🤖 CI/CD & Telegram Bot Integration

This repository comes with an automated notification pipeline powered by GitLab CI (`.gitlab-ci.yml`). 
Whenever a developer pushes new code, the pipeline will automatically send a notification message via a Telegram Bot.

---

## 🧩 Modifying the Codebase

- **Data Models**: Add new entities in `src/main/java/com/example/lms/*/entity`.
- **Database Scripts**: Place SQL migration scripts in `src/main/resources/db/migration/`. Flyway will apply them automatically on boot.
- **Environment Variables**: Make sure you have an `.env` file specifying your configured database credentials and `JWT_SECRET`. Docker Compose naturally picks these up to run the services.
# Java-OOP-PTIT
