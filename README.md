# HMCTS Task Management API

This project is a Spring Boot REST API developed as part of the HMCTS coding challenge.
It provides functionality to create, retrieve, update, filter, and delete tasks (cases) with proper validation, error handling, and persistence using PostgreSQL.

---

## 🚀 Tech Stack

- Java 21
- Spring Boot 3
- Spring Web
- Spring Data JPA
- PostgreSQL
- Hibernate Validator (Jakarta Validation)
- Gradle
- JUnit 5 + Mockito
- Testcontainers (integration testing)
- RestAssured (smoke testing)
- HikariCP (connection pooling)

---

## 🧱 Architecture

Controller → Service → Repository → Database

---

## 📦 Running the Application

### Prerequisites
- Java 21
- PostgreSQL running locally

### Database Setup
CREATE DATABASE taskdb;

application.yaml:
spring:
datasource:
url: jdbc:postgresql://localhost:5432/taskdb
username: postgres
password: postgres

### Run
./gradlew bootRun

App runs at:
http://localhost:4000

---

## 📖 API Documentation
http://localhost:4000/swagger-ui/index.html

---

## 📌 Endpoints
POST /tasks
GET /tasks
GET /tasks?status=TODO
GET /tasks/{id}
PATCH /tasks/{id}/status
DELETE /tasks/{id}

---

## 🧪 Testing
./gradlew test

---

## 🔐 Validation & Error Handling
- Uses @Valid
- Centralised exception handling
- Proper HTTP status codes

---


## 🔒 Security
Authentication and authorization were not implemented as they were not part of the challenge requirements.

In a production system, this API would be secured using:

- Spring Security
- Role-based access control (RBAC)
- JWT or OAuth2 authentication

---

## 👤 Author
Claudio Felgueiras
