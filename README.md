# 🎓 SCOTS — Smart Career Outcome Tracking System

A full-stack web application for tracking student placements, company visits, recruitment rounds, and career outcomes across a college.

## Tech Stack

| Layer | Technology |
|-------|-----------|
| **Frontend** | Angular 19+ with Tailwind-inspired CSS Design System |
| **Backend** | Spring Boot 4.0 (Java 21) |
| **Database** | H2 In-Memory (MySQL-ready) |
| **Security** | Spring Security + JWT (JJWT) |
| **ORM** | Spring Data JPA (Hibernate) |

## Quick Start

### Prerequisites
- **Java 21** (JDK)
- **Node.js 18+** and npm

### 1. Start Backend (Port 8080)

```bash
cd scots-backend
./mvnw spring-boot:run
# Windows: .\mvnw.cmd spring-boot:run
```

### 2. Start Frontend (Port 4200)

```bash
cd scots-frontend
npm start
```

### 3. Open in Browser

Navigate to: **http://localhost:4200**

## Demo Accounts

All accounts use password: `password123`

| Username | Role | Department |
|----------|------|-----------|
| `principal` | PRINCIPAL | Administration |
| `hod_cs` | HOD | Computer Science |
| `hod_ec` | HOD | Electronics |
| `faculty_cs` | FACULTY | Computer Science |
| `faculty_ec` | FACULTY | Electronics |
| `student1` - `student6` | STUDENT | CS / EC |

## User Roles & Permissions

| Action | Principal | HOD | Faculty | Student |
|--------|:---------:|:---:|:-------:|:-------:|
| View Dashboard | ✅ College-wide | ✅ Dept-level | ✅ Class-level | ✅ Personal |
| Manage Users | ✅ Create HOD | ✅ Create Faculty/Students | ❌ | ❌ |
| Manage Companies | ✅ Full CRUD | ✅ Create/Edit | ❌ | ❌ |
| Delete Companies | ✅ | ❌ | ❌ | ❌ |
| View Companies | ✅ | ✅ | ✅ | ✅ |
| Apply to Companies | ❌ | ❌ | ❌ | ✅ |
| Update Application Status | ✅ | ✅ | ✅ | ❌ |
| View Applications | ✅ All | ✅ Dept | ✅ Class | ✅ Own |

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/login` | Authenticate & get JWT |
| GET/POST/PUT/DELETE | `/api/users` | User management |
| GET/POST/PUT/DELETE | `/api/companies` | Company management |
| GET/POST | `/api/companies/{id}/rounds` | Round management |
| GET/POST/PUT | `/api/applications` | Application tracking |
| GET | `/api/dashboard` | Role-specific dashboard |

## Project Structure

```
scots/
├── scots-backend/          # Spring Boot (Java 21)
│   └── src/main/java/com/scots/
│       ├── config/         # Security, JWT, CORS, DataLoader
│       ├── controller/     # REST controllers (5)
│       ├── dto/            # Request/Response DTOs (records)
│       ├── entity/         # JPA entities (5 + BaseEntity)
│       ├── enums/          # Role, Status enums (4)
│       ├── exception/      # Global exception handler
│       ├── filter/         # JWT auth filter
│       ├── repository/     # Spring Data JPA repos (5)
│       ├── service/        # Business logic (5 services)
│       └── util/           # JWT utility
│
├── scots-frontend/         # Angular 19+ SPA
│   └── src/app/
│       ├── core/           # Auth service, guard, interceptor, API service
│       ├── features/
│       │   ├── auth/       # Login page
│       │   ├── dashboard/  # Role-adaptive dashboard
│       │   ├── users/      # User management (CRUD)
│       │   ├── companies/  # Company list + detail
│       │   └── applications/ # Application tracking
│       └── layout/         # Sidebar + header layout
│
└── database/
    └── schema.sql          # MySQL-compatible schema
```

## Switching to MySQL

1. Update `scots-backend/src/main/resources/application.yml`:
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/scotsdb
    driver-class-name: com.mysql.cj.jdbc.Driver
    username: root
    password: your_password
  jpa:
    database-platform: org.hibernate.dialect.MySQLDialect
    hibernate:
      ddl-auto: update
```

2. Run `database/schema.sql` against your MySQL instance.
