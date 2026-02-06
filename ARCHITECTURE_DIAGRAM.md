# System Architecture

## Current Deployment Architecture (Local Development Mode)

```
┌─────────────────────────────────────────────────────────────────┐
│                        Your Computer                             │
│                                                                  │
│  ┌────────────────┐      ┌────────────────┐      ┌───────────┐ │
│  │   Terminal 1   │      │   Terminal 2   │      │  Browser  │ │
│  │                │      │                │      │           │ │
│  │   Backend      │      │   Frontend     │      │  User     │ │
│  │   (Maven)      │      │   (npm)        │      │ Interface │ │
│  │                │      │                │      │           │ │
│  │  Port: 8080    │      │  Port: 3000    │      │           │ │
│  └────────┬───────┘      └────────┬───────┘      └─────┬─────┘ │
│           │                       │                     │       │
│           │                       │                     │       │
│           │                       └─────────────────────┘       │
│           │                         HTTP Requests               │
│           │                                                     │
│           │                                                     │
│           │  JDBC Connection                                    │
│           │  (localhost:5433)                                   │
│           │                                                     │
│           ▼                                                     │
│  ┌─────────────────────────────────────────────────────┐       │
│  │              Docker Container                        │       │
│  │                                                      │       │
│  │         PostgreSQL Database                          │       │
│  │         Port: 5433 → 5432                           │       │
│  │         Database: assetdb                            │       │
│  │                                                      │       │
│  └──────────────────────────────────────────────────────┘       │
│                                                                  │
└─────────────────────────────────────────────────────────────────┘
```

---

## Alternative: Full Docker Deployment Mode

```
┌─────────────────────────────────────────────────────────────────┐
│                        Your Computer                             │
│                                                                  │
│                          ┌───────────┐                           │
│                          │  Browser  │                           │
│                          │           │                           │
│                          │  User     │                           │
│                          │ Interface │                           │
│                          └─────┬─────┘                           │
│                                │                                 │
│                                │ HTTP Requests                   │
│                                │                                 │
│  ┌─────────────────────────────┼──────────────────────────────┐ │
│  │         Docker Network      │                              │ │
│  │                             │                              │ │
│  │  ┌──────────────────────────▼───────────────────────────┐ │ │
│  │  │         Frontend Container (nginx)                   │ │ │
│  │  │         Port: 3000 → 80                             │ │ │
│  │  └──────────────────────────┬───────────────────────────┘ │ │
│  │                             │                              │ │
│  │                             │ API Calls                    │ │
│  │                             │                              │ │
│  │  ┌──────────────────────────▼───────────────────────────┐ │ │
│  │  │         Backend Container (Spring Boot)              │ │ │
│  │  │         Port: 8080                                   │ │ │
│  │  └──────────────────────────┬───────────────────────────┘ │ │
│  │                             │                              │ │
│  │                             │ JDBC Connection              │ │
│  │                             │                              │ │
│  │  ┌──────────────────────────▼───────────────────────────┐ │ │
│  │  │         PostgreSQL Container                         │ │ │
│  │  │         Port: 5433 → 5432                           │ │ │
│  │  │         Database: assetdb                            │ │ │
│  │  └──────────────────────────────────────────────────────┘ │ │
│  │                                                            │ │
│  └────────────────────────────────────────────────────────────┘ │
│                                                                  │
└─────────────────────────────────────────────────────────────────┘
```

---

## Application Architecture (Modules)

```
┌─────────────────────────────────────────────────────────────────┐
│                   Ai Nexus Asset Management System               │
└─────────────────────────────────────────────────────────────────┘
                              │
                              │
        ┌─────────────────────┴─────────────────────┐
        │                                           │
        ▼                                           ▼
┌───────────────────┐                    ┌──────────────────────┐
│    MODULE 1       │                    │     MODULE 2         │
│                   │                    │                      │
│  Authentication   │                    │  Asset Management    │
│  & Authorization  │                    │                      │
│                   │                    │                      │
│  ┌─────────────┐  │                    │  ┌────────────────┐ │
│  │ JWT Tokens  │  │                    │  │ Employees      │ │
│  └─────────────┘  │                    │  └────────────────┘ │
│                   │                    │                      │
│  ┌─────────────┐  │                    │  ┌────────────────┐ │
│  │ Login/      │  │                    │  │ Assets         │ │
│  │ Logout      │  │                    │  └────────────────┘ │
│  └─────────────┘  │                    │                      │
│                   │                    │  ┌────────────────┐ │
│  ┌─────────────┐  │                    │  │ Assignments    │ │
│  │ RBAC        │  │                    │  └────────────────┘ │
│  │ - ADMIN     │  │                    │                      │
│  │ - USER      │  │                    │  ┌────────────────┐ │
│  └─────────────┘  │                    │  │ Dashboard      │ │
│                   │                    │  └────────────────┘ │
└───────────────────┘                    └──────────────────────┘
```

---

## Technology Stack

```
┌─────────────────────────────────────────────────────────────────┐
│                          Frontend Layer                          │
│                                                                  │
│  React 18  │  React Router  │  Axios  │  CSS3  │  JWT Auth     │
│                                                                  │
└──────────────────────────────┬───────────────────────────────────┘
                               │
                               │ REST API (JSON)
                               │ JWT Bearer Token
                               │
┌──────────────────────────────▼───────────────────────────────────┐
│                          Backend Layer                           │
│                                                                  │
│  Spring Boot 3.2  │  Spring Security  │  Spring Data JPA       │
│  JWT Util  │  BCrypt  │  Hibernate  │  SpringDoc OpenAPI       │
│                                                                  │
└──────────────────────────────┬───────────────────────────────────┘
                               │
                               │ JDBC
                               │
┌──────────────────────────────▼───────────────────────────────────┐
│                        Database Layer                            │
│                                                                  │
│                    PostgreSQL 15                                 │
│                                                                  │
│  Tables: users, employees, assets, asset_assignments            │
│                                                                  │
└─────────────────────────────────────────────────────────────────┘
```

---

## Authentication Flow

```
┌─────────┐                                                ┌─────────┐
│ Browser │                                                │ Backend │
└────┬────┘                                                └────┬────┘
     │                                                          │
     │  1. POST /api/auth/login                                │
     │     { username, password }                              │
     ├────────────────────────────────────────────────────────►│
     │                                                          │
     │                                      2. Validate user    │
     │                                         BCrypt check     │
     │                                         Generate JWT     │
     │                                                          │
     │  3. Response: { token, username, role }                 │
     │◄────────────────────────────────────────────────────────┤
     │                                                          │
     │  4. Store token in localStorage                         │
     │                                                          │
     │  5. GET /api/employees                                  │
     │     Header: Authorization: Bearer <token>               │
     ├────────────────────────────────────────────────────────►│
     │                                                          │
     │                                      6. Validate JWT     │
     │                                         Extract role     │
     │                                         Check permission │
     │                                                          │
     │  7. Response: Employee data                             │
     │◄────────────────────────────────────────────────────────┤
     │                                                          │
```

---

## Role-Based Access Control

```
┌──────────────────────────────────────────────────────────────┐
│                         User Roles                            │
└──────────────────────────────────────────────────────────────┘
                              │
                              │
        ┌─────────────────────┴─────────────────────┐
        │                                           │
        ▼                                           ▼
┌───────────────────┐                    ┌──────────────────────┐
│   ADMIN ROLE      │                    │    USER ROLE         │
│                   │                    │                      │
│  Full Access:     │                    │  Read-Only Access:   │
│                   │                    │                      │
│  ✓ View all data  │                    │  ✓ View all data    │
│  ✓ Create         │                    │  ✗ Create           │
│  ✓ Update         │                    │  ✗ Update           │
│  ✓ Delete         │                    │  ✗ Delete           │
│  ✓ Assign assets  │                    │  ✗ Assign assets    │
│  ✓ Return assets  │                    │  ✗ Return assets    │
│                   │                    │                      │
│  UI: All buttons  │                    │  UI: No action      │
│      visible      │                    │      buttons        │
│                   │                    │                      │
└───────────────────┘                    └──────────────────────┘
```

---

## Data Flow Example: Creating an Employee

```
1. User clicks "Add Employee" button (ADMIN only)
   │
   ▼
2. Frontend shows modal form
   │
   ▼
3. User fills form and submits
   │
   ▼
4. Frontend sends POST request with JWT token
   POST /api/employees
   Header: Authorization: Bearer <token>
   Body: { firstName, lastName, email, ... }
   │
   ▼
5. Backend validates JWT token
   │
   ▼
6. Backend checks user role (must be ADMIN)
   │
   ▼
7. Backend validates employee data
   │
   ▼
8. Backend saves to database
   INSERT INTO employees ...
   │
   ▼
9. Backend returns created employee
   Response: { id: 1, firstName: "John", ... }
   │
   ▼
10. Frontend updates employee list
    │
    ▼
11. User sees new employee in table
```

---

## Security Layers

```
┌─────────────────────────────────────────────────────────────────┐
│                        Security Layers                           │
└─────────────────────────────────────────────────────────────────┘

Layer 1: Frontend Route Protection
├─ AuthContext checks if user is logged in
├─ Redirects to login if no token
└─ Hides action buttons based on role

Layer 2: HTTP Request Security
├─ JWT token sent in Authorization header
├─ CORS configuration allows only trusted origins
└─ HTTPS in production (recommended)

Layer 3: Backend Authentication
├─ JwtAuthenticationFilter validates token
├─ Extracts username and role from token
└─ Sets SecurityContext for request

Layer 4: Backend Authorization
├─ @PreAuthorize annotations on endpoints
├─ Role-based access control (RBAC)
└─ Returns 403 Forbidden if unauthorized

Layer 5: Database Security
├─ Passwords hashed with BCrypt
├─ Prepared statements prevent SQL injection
└─ Connection credentials in environment variables
```

---

## Port Mapping

### Local Development Mode (Current)
```
Service         Local Port    Container Port    Protocol
─────────────────────────────────────────────────────────
PostgreSQL      5433          5432              TCP
Backend         8080          -                 HTTP
Frontend        3000          -                 HTTP
```

### Docker Mode
```
Service         Local Port    Container Port    Protocol
─────────────────────────────────────────────────────────
PostgreSQL      5433          5432              TCP
Backend         8080          8080              HTTP
Frontend        3000          80                HTTP
```

---

## File Structure by Module

```
Module 1: Authentication & Authorization
├── Backend
│   ├── model/User.java
│   ├── repository/UserRepository.java
│   ├── service/AuthService.java
│   ├── controller/AuthController.java
│   ├── security/SecurityConfig.java
│   ├── security/JwtUtil.java
│   ├── security/JwtAuthenticationFilter.java
│   ├── dto/LoginRequest.java
│   └── dto/LoginResponse.java
└── Frontend
    ├── context/AuthContext.js
    ├── components/Login.js
    └── components/Login.css

Module 2: Asset Management
├── Backend
│   ├── model/Employee.java
│   ├── model/Asset.java
│   ├── model/AssetAssignment.java
│   ├── repository/EmployeeRepository.java
│   ├── repository/AssetRepository.java
│   ├── repository/AssetAssignmentRepository.java
│   ├── service/EmployeeService.java
│   ├── service/AssetService.java
│   ├── service/AssetAssignmentService.java
│   ├── controller/EmployeeController.java
│   ├── controller/AssetController.java
│   └── controller/AssetAssignmentController.java
└── Frontend
    ├── components/Dashboard.js
    ├── components/EmployeeList.js
    ├── components/AssetList.js
    ├── components/AssignmentList.js
    ├── components/Navigation.js
    └── services/api.js
```

---

## Summary

**Current Setup**: Local Development Mode
- PostgreSQL in Docker (port 5433)
- Backend via Maven (port 8080)
- Frontend via npm (port 3000)

**Architecture**: Two-module system
- Module 1: Authentication & Authorization
- Module 2: Asset Management

**Security**: Multi-layer approach
- JWT tokens
- Role-based access control
- BCrypt password hashing
- Protected routes and endpoints
