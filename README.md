# HRMS: Human Resource Management System (REST API)

A backend for managing an organization's personnel records, built with **Spring Boot 3**, **Spring Security + JWT** and **PostgreSQL**. It covers the full employee lifecycle: hiring, staffing table, vacations, sick leave, awards, disciplinary actions, document storage, retirement and archiving.

![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-6DB33F?logo=springboot)
![Spring Security](https://img.shields.io/badge/Spring%20Security-JWT-6DB33F?logo=springsecurity)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-17-336791?logo=postgresql)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker)
![Swagger](https://img.shields.io/badge/OpenAPI-Swagger%20UI-85EA2D?logo=swagger)

---

## Features

| Module | What it does |
|---|---|
| **Authentication** | Login, register, refresh token, logout with token blacklisting (JWT, stateless) |
| **Users** | Admin creates users, changes passwords, deletes accounts; roles `ADMIN`, `USER`, `EMPLOYEE` |
| **Departments** | Create, list, delete departments |
| **Staff positions** | Staffing table per department; vacancies and filled positions, filtered by department or position |
| **Employees** | Full CRUD, filtering by age and other criteria, young-employee report, staff table view |
| **Employee archive** | Dismissed employees are moved to an archive instead of being lost |
| **Vacation schedule** | Yearly vacation plan, current-month vacations, filtering by department, archive |
| **Sick leave** | Sick-leave records per employee, with archive |
| **Awards** | Awards (cash bonus, watch, certificate of honor, badge, early promotion) per employee |
| **Punishments** | Disciplinary actions (warning, reprimand, strict reprimand, fine) per employee |
| **Pensioners** | Retired employees with retirement reason, filtered by department |
| **Documents** | Upload, update, download, filter and search employee files (multipart) |

## Tech stack

- **Java 17**, **Spring Boot 3.5** (Web, Data JPA, Validation)
- **Spring Security** with **JWT** (jjwt 0.11.5), BCrypt password hashing, refresh tokens and token blacklist
- **PostgreSQL 17**, Hibernate / JPA
- **springdoc-openapi**: Swagger UI with Bearer auth
- **Docker** multi-stage build + **Docker Compose** (app + database)
- Layered architecture: Controller → Service → Repository, DTOs and mappers, global exception handler

## Architecture

```
src/main/java/uz/company/hrms
├── config/        # OpenAPI / Swagger configuration
├── controller/    # REST controllers (11 modules)
├── dto/           # Request / response DTOs
├── entity/        # JPA entities
├── enums/         # Role, Rank, AwardType, PunishmentType, DocumentType ...
├── exeption/      # Custom exceptions + GlobalExceptionHandler
├── mapper/        # Entity <-> DTO mappers
├── repository/    # Spring Data JPA repositories
├── security/      # SecurityConfig, JwtAuthFilter, JwtService, AuthService
└── service/       # Business logic (interfaces + Impl)
```

## API overview

All endpoints except `/api/auth/**` and Swagger require a valid JWT with the `ADMIN` authority.

| Area | Base path | Main endpoints |
|---|---|---|
| Auth | `/api/auth` | `POST /register`, `POST /login`, `POST /refresh`, `POST /logout` |
| Users | `/api/users` | `POST`, `GET`, `PATCH /{id}/password`, `DELETE /{id}` |
| Departments | `/api/department` | `POST`, `GET`, `DELETE /{id}` |
| Staff positions | `/api/staff-position` | `POST`, `GET /vacancies`, `GET /full` (+ `/department`, `/position` filters) |
| Employees | `/api/employees` | `POST`, `GET`, `PUT /{id}`, `DELETE`, `GET /filter`, `GET /filter-age`, `GET /young`, `GET /archive`, `GET /staff-table` |
| Vacations | `/api/vacation-schedule` | `POST`, `PUT /{id}`, `GET`, `GET /department`, `GET /current-month`, `GET /archive`, `DELETE /{id}` |
| Sick leave | `/api/sick-leave` | `POST`, `GET`, `GET /employee/name`, `GET /archive`, `DELETE /{id}` |
| Awards | `/api/awards` | `POST`, `GET`, `PUT /{id}`, `GET /employee/name`, `GET /employees`, `DELETE /{id}` |
| Punishments | `/api/punishments` | `POST`, `GET`, `PUT /{id}`, `GET /employee/name`, `GET /employees`, `DELETE /{id}` |
| Pensioners | `/api/pensioners` | `POST`, `GET`, `GET /department`, `DELETE /{id}` |
| Documents | `/api/documents` | `POST /upload`, `PUT /{documentId}`, `GET /employee/{id}`, `GET /download/{id}`, `GET /filter`, `GET /search`, `GET /count/{employeeId}` |

Full interactive documentation is available in Swagger UI once the app is running.

## Getting started

### Option 1: Docker Compose (recommended)

```bash
git clone https://github.com/Qoxxoraliyev/hrms.git
cd hrms
docker compose up --build
```

- API: `http://localhost:8081`
- Swagger UI: `http://localhost:8081/swagger-ui/index.html`
- PostgreSQL: `localhost:5433` (database `hrms_db`)

### Option 2: Run locally

Requirements: JDK 17, PostgreSQL running with a database named `hrms_db`.

```bash
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/hrms_db
export SPRING_DATASOURCE_USERNAME=postgres
export SPRING_DATASOURCE_PASSWORD=your_password
./mvnw spring-boot:run
```

Swagger UI: `http://localhost:8080/swagger-ui/index.html`

### Trying the API

1. You need an account with the `ADMIN` role. `POST /api/auth/register` creates accounts with the `USER` role, so promote the first one to `ADMIN` in the database; after that, admins create other users via `/api/users`.
2. `POST /api/auth/login` and copy the `accessToken` from the response.
3. In Swagger UI click **Authorize** and paste the token.
4. Call any protected endpoint. When the token expires, use `POST /api/auth/refresh`.

## Configuration

| Property | Env variable | Default |
|---|---|---|
| `spring.datasource.url` | `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/hrms_db` |
| `spring.datasource.username` | `SPRING_DATASOURCE_USERNAME` | `postgres` |
| `spring.datasource.password` | `SPRING_DATASOURCE_PASSWORD` | – |
| `jwt.expiration` | – | `86400000` (24 h) |
| `file.upload-dir` | – | `uploads` |

## Author

**Qoxxoraliyev**, Java Backend Developer
GitHub: [@Qoxxoraliyev](https://github.com/Qoxxoraliyev)

Open to freelance work on Spring Boot backends, REST APIs and database design.
