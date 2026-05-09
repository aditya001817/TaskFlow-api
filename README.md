# ⚡ TaskFlow — Backend Project

A full-stack task management app built with **Node.js + Express + MongoDB** (backend) and **React + Vite** (frontend), featuring JWT authentication, role-based access control, and a complete REST API with Swagger documentation.

---

## 🏗️ Project Structure

```
project/
├── backend/
│   ├── src/main/java/com/taskflow/
│       ├── TaskflowApplication.java        # Entry point
│        ├── config/
│        │   ├── SecurityConfig.java         # Spring Security + CORS + filter chain
│        │   └── SwaggerConfig.java          # OpenAPI 3 with bearer auth
│        ├── controller/
│        │   ├── AuthController.java         # /api/v1/auth/**
│        │   ├── TaskController.java         # /api/v1/tasks/**
│        │   └── AdminController.java        # /api/v1/admin/users/** (admin only)
│        ├── dto/
│        │   ├── request/                    # RegisterRequest, LoginRequest, TaskRequest, UpdateTaskRequest
│        │   └── response/                   # ApiResponse, AuthResponse, TaskResponse, UserResponse, PageResponse
│        ├── entity/
│        │   ├── User.java                   # Implements UserDetails; roles: USER, ADMIN
│        │   └── Task.java                   # Status: TODO/IN_PROGRESS/DONE; Priority: LOW/MEDIUM/HIGH
│        ├── exception/
│        │   ├── AppException.java           # Custom exception with HTTP status
│        │   └── GlobalExceptionHandler.java # @RestControllerAdvice — handles all errors
│        ├── repository/
│        │   ├── UserRepository.java
│        │   └── TaskRepository.java         # JPQL with optional status/priority filtering
│        ├── security/
│        │   ├── JwtTokenProvider.java       # Generate, validate, extract JWT
│        │   ├── JwtAuthFilter.java          # OncePerRequestFilter — attaches auth to SecurityContext
│        │   └── UserDetailsServiceImpl.java # Loads user from DB by email
│        └── service/
│            ├── AuthService.java            # Register + login logic
│            ├── TaskService.java            # CRUD + ownership checks
│            └── UserService.java            # Admin user management
├── frontend/
│   ├── index.html
│   ├── vite.config.js
│   ├── Dockerfile
│   ├── nginx.conf
│   └── src/
│       ├── App.jsx
│       ├── context/        # AuthContext (global state)
│       ├── services/       # Axios API client
│       ├── pages/          # Login, Register, Dashboard, Admin
│       └── components/     # Navbar, TaskCard, TaskModal
└── docker-compose.yml
```

---

## ✅ Features Implemented

### Backend
|---|---|
| User registration & login | `AuthService` + BCrypt (strength 12) |
| JWT authentication | `JwtTokenProvider` + `JwtAuthFilter` |
| Role-based access control | `SecurityConfig` + `@PreAuthorize` |
| Task CRUD with ownership | `TaskService` — users own tasks, admins see all |
| Input validation | `@Valid` + Jakarta Validation annotations |
| API versioning | All routes under `/api/v1/` |
| Swagger docs | SpringDoc OpenAPI at `/swagger-ui.html` |
| Pagination & filtering | `Page<T>` with JPQL optional params |
| Global error handling | `GlobalExceptionHandler` |
| Docker + PostgreSQL | Multi-stage Dockerfile + Compose |

### Frontend
- ✅ Register / Login forms with client-side validation
- ✅ **Protected routes** — redirect to login if not authenticated
- ✅ **Admin-only route** for user management panel
- ✅ Task dashboard with stats, filters, create/edit/delete
- ✅ Responsive UI with priority-color-coded task cards
- ✅ Auth context with localStorage token persistence

### DevOps
- ✅ **Docker Compose** — spins up MongoDB, backend, and frontend
- ✅ Multi-stage Docker build for frontend (Vite → nginx)
- ✅ Nginx reverse proxy for SPA routing + API proxy

---

## 🚀 Quick Start

### Option 1 — Docker Compose (easiest)

```bash
# From the project root (where docker-compose.yml is):
docker-compose up --build

# Spring Boot API:  http://localhost:8080/api/v1
# Swagger UI:       http://localhost:8080/swagger-ui.html
# Frontend:         http://localhost:3000
```

### Option 2 — Local Development

**Prerequisites:** Java 17+, Maven 3.9+, PostgreSQL running locally

```bash
# 1. Create the database
psql -U postgres -c "CREATE DATABASE taskflow;"

# 2. Run the backend
cd springboot-backend
mvn spring-boot:run
# OR build and run the jar:
mvn package -DskipTests && java -jar target/taskflow-backend-1.0.0.jar
```

The app auto-creates tables via `spring.jpa.hibernate.ddl-auto=update`.
```

**Frontend:**
```bash
cd frontend
npm install
npm run dev             # Starts on :3000, proxies /api → :5000
```

---

## 📡 API Reference

### Auth (public)
| Method | Endpoint                    | Body                        |
|--------|-----------------------------|-----------------------------|
| POST   | `/api/v1/auth/register`     | `{name, email, password}`   |
| POST   | `/api/v1/auth/login`        | `{email, password}`         |
| GET    | `/api/v1/auth/me`           | —                           |

### Tasks (requires JWT)
| Method | Endpoint                    | Notes                                      |
|--------|-----------------------------|--------------------------------------------|
| GET    | `/api/v1/tasks`             | `?status=todo&priority=high&page=1&size=10` |
| POST   | `/api/v1/tasks`             | Create task                                |
| GET    | `/api/v1/tasks/{id}`        | Users can only see own tasks               |
| PUT    | `/api/v1/tasks/{id}`        | Partial update supported                   |
| DELETE | `/api/v1/tasks/{id}`        | Owner or admin                             |

### Admin — Users (requires ADMIN role)
| Method | Endpoint                           | Notes           |
|--------|------------------------------------|-----------------|
| GET    | `/api/v1/admin/users`              | List all users  |
| GET    | `/api/v1/admin/users/{id}`         | Single user     |
| PUT    | `/api/v1/admin/users/{id}/role`    | `{role: "admin"}` |
| DELETE | `/api/v1/admin/users/{id}`         | Deactivates user |

---


## 🔐 Using the JWT

```bash
# 1. Register
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Alice","email":"alice@example.com","password":"secret1"}'

# 2. Use the token
curl http://localhost:8080/api/v1/tasks \
  -H "Authorization: Bearer <your_token>"
```

---

## 🌱 Key Design Decisions

- **`User` implements `UserDetails`** — no separate adapter class needed; Spring Security works directly with the entity.
- **Double RBAC protection** — routes locked in `SecurityConfig` AND `@PreAuthorize` on controllers.
- **`PageResponse<T>` generic wrapper** — consistent paginated envelope across all list endpoints.
- **JPQL optional filtering** — single query with nullable params avoids combinatorial repository methods.
- **`@RestControllerAdvice`** — all exceptions centralized; controllers stay clean.
