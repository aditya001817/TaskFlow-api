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
- ✅ User registration & login with **bcrypt** password hashing
- ✅ **JWT** authentication (7-day expiry, auto-attach via axios interceptor)
- ✅ **Role-based access control** — `user` and `admin` roles
- ✅ Full **CRUD** for Tasks with pagination, filtering by status & priority
- ✅ **Admin-only** user management (list, role toggle, deactivate)
- ✅ **API versioning** — all routes under `/api/v1/`
- ✅ **Input validation** via `express-validator`
- ✅ **Swagger/OpenAPI 3.0** docs at `/api-docs`
- ✅ **Rate limiting** (100 req / 15 min per IP)
- ✅ Security headers via `helmet`
- ✅ Global error handler with Mongoose error normalization
- ✅ MongoDB with Mongoose (indexes, schema validation)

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

### Option 1 — Docker (Recommended)

```bash
# 1. Clone and enter the project
cd project

# 2. Create backend .env from example
cp backend/.env.example backend/.env
# Edit JWT_SECRET in backend/.env

# 3. Start everything
docker-compose up --build

# App:     http://localhost:3000
# API:     http://localhost:5000/api/v1
# Swagger: http://localhost:5000/api-docs
```

### Option 2 — Local Development

**Backend:**
```bash
cd backend
npm install
cp .env.example .env    # Set MONGO_URI and JWT_SECRET
npm run dev             # Starts on :5000
```

**Frontend:**
```bash
cd frontend
npm install
npm run dev             # Starts on :3000, proxies /api → :5000
```

---

## 📡 API Reference

### Auth
| Method | Endpoint             | Auth | Description        |
|--------|----------------------|------|--------------------|
| POST   | /api/v1/auth/register | ❌   | Register new user  |
| POST   | /api/v1/auth/login    | ❌   | Login, get JWT     |
| GET    | /api/v1/auth/me       | ✅   | Get current user   |

### Tasks
| Method | Endpoint             | Auth | Description               |
|--------|----------------------|------|---------------------------|
| GET    | /api/v1/tasks        | ✅   | List tasks (paginated)    |
| POST   | /api/v1/tasks        | ✅   | Create task               |
| GET    | /api/v1/tasks/:id    | ✅   | Get single task           |
| PUT    | /api/v1/tasks/:id    | ✅   | Update task               |
| DELETE | /api/v1/tasks/:id    | ✅   | Delete task               |

### Users (Admin only)
| Method | Endpoint                  | Auth       | Description        |
|--------|---------------------------|------------|--------------------|
| GET    | /api/v1/users             | ✅ Admin   | List all users     |
| GET    | /api/v1/users/:id         | ✅ Admin   | Get user           |
| PUT    | /api/v1/users/:id/role    | ✅ Admin   | Update role        |
| DELETE | /api/v1/users/:id         | ✅ Admin   | Deactivate user    |

**Query params for GET /tasks:** `status`, `priority`, `page`, `limit`

---

## 🔐 Authentication

Include the JWT in every protected request:
```
Authorization: Bearer <your_token_here>
```

---

## 🌱 Scalability Notes

- **Modular MVC** structure makes adding new resources trivial (copy a controller/route/validator set)
- **API versioning** (`/v1/`) allows introducing `/v2/` without breaking existing clients
- MongoDB **indexes** on `{ createdBy, status }` for fast filtered queries
- **Rate limiting** prevents abuse at the API gateway layer
- Docker Compose can be extended with Redis for caching, or replaced by Kubernetes for production
