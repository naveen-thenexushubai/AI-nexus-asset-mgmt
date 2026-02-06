# Ai Nexus Asset Management System - Design Document

## System Overview

The Ai Nexus Asset Management System is a modern, role-based web application built as a unified system with two main modules:

1. **Authentication & Authorization Module**: Provides secure JWT-based authentication with role-based access control
2. **Asset Management Module**: Core business functionality for tracking employees, assets, and assignments

The application features a contemporary design language with gradient backgrounds, glassmorphism effects, and smooth animations throughout.

## System Architecture

### High-Level Architecture
```
┌─────────────────┐
│   React UI      │
│  (Port 3000)    │
│                 │
│  Module 1:      │
│  - Login        │
│  - Auth Context │
│                 │
│  Module 2:      │
│  - Dashboard    │
│  - Employees    │
│  - Assets       │
│  - Assignments  │
└────────┬────────┘
         │ HTTP/REST + JWT
         ▼
┌─────────────────┐
│  Spring Boot    │
│   Backend       │
│  (Port 8080)    │
│                 │
│  Module 1:      │
│  - Security     │
│  - JWT Auth     │
│  - User Mgmt    │
│                 │
│  Module 2:      │
│  - Employee API │
│  - Asset API    │
│  - Assignment   │
└────────┬────────┘
         │ JDBC
         ▼
┌─────────────────┐
│   PostgreSQL    │
│   Database      │
│  (Port 5432)    │
│                 │
│  - users        │
│  - employees    │
│  - assets       │
│  - assignments  │
└─────────────────┘
```

### Technology Stack Details
- **Backend Framework**: Spring Boot 3.2.x with Java 17
- **Frontend Framework**: React 18.x with React Router
- **Database**: PostgreSQL 15
- **ORM**: Spring Data JPA with Hibernate
- **Security**: Spring Security with JWT
- **API Documentation**: SpringDoc OpenAPI (Swagger)
- **Build Tools**: Maven (backend), npm (frontend)
- **Containerization**: Docker with Docker Compose

---

# MODULE 1: Authentication & Authorization Design

## Module Architecture

### Components
1. **Frontend Components**
   - Login.js - Login interface
   - AuthContext.js - Authentication state management
   - Protected routes - Route guards

2. **Backend Components**
   - SecurityConfig.java - Spring Security configuration
   - JwtUtil.java - JWT token generation and validation
   - JwtAuthenticationFilter.java - Request authentication filter
   - AuthController.java - Authentication endpoints
   - AuthService.java - Authentication business logic
   - UserRepository.java - User data access

3. **Database**
   - users table - User credentials and roles

## Authentication Flow

```
┌──────────┐                ┌──────────┐                ┌──────────┐
│  User    │                │ Frontend │                │ Backend  │
└────┬─────┘                └────┬─────┘                └────┬─────┘
     │                           │                           │
     │ 1. Enter credentials      │                           │
     ├──────────────────────────>│                           │
     │                           │                           │
     │                           │ 2. POST /api/auth/login   │
     │                           ├──────────────────────────>│
     │                           │                           │
     │                           │                           │ 3. Validate
     │                           │                           │    credentials
     │                           │                           │
     │                           │ 4. Return JWT + user info │
     │                           │<──────────────────────────┤
     │                           │                           │
     │                           │ 5. Store token            │
     │                           │    in localStorage        │
     │                           │                           │
     │ 6. Redirect to dashboard  │                           │
     │<──────────────────────────┤                           │
     │                           │                           │
     │ 7. Access protected page  │                           │
     ├──────────────────────────>│                           │
     │                           │                           │
     │                           │ 8. API request with token │
     │                           ├──────────────────────────>│
     │                           │    Authorization: Bearer  │
     │                           │                           │
     │                           │                           │ 9. Validate
     │                           │                           │    token & role
     │                           │                           │
     │                           │ 10. Return data           │
     │                           │<──────────────────────────┤
     │                           │                           │
     │ 11. Display data          │                           │
     │<──────────────────────────┤                           │
```

## Security Configuration

### JWT Token Structure
```json
{
  "sub": "admin",
  "role": "ADMIN",
  "iat": 1707217200,
  "exp": 1707303600
}
```

### Role-Based Access Control

#### Endpoint Protection
| HTTP Method | Endpoint Pattern | ADMIN | USER |
|-------------|-----------------|-------|------|
| POST        | /api/auth/login | ✅ Public | ✅ Public |
| GET         | /api/employees  | ✅ | ✅ |
| POST        | /api/employees  | ✅ | ❌ 403 |
| PUT         | /api/employees/{id} | ✅ | ❌ 403 |
| DELETE      | /api/employees/{id} | ✅ | ❌ 403 |
| GET         | /api/assets     | ✅ | ✅ |
| POST        | /api/assets     | ✅ | ❌ 403 |
| PUT         | /api/assets/{id} | ✅ | ❌ 403 |
| DELETE      | /api/assets/{id} | ✅ | ❌ 403 |
| GET         | /api/assignments | ✅ | ✅ |
| POST        | /api/assignments | ✅ | ❌ 403 |
| PUT         | /api/assignments/{id}/return | ✅ | ❌ 403 |

### Password Security
- **Hashing Algorithm**: BCrypt with salt
- **Strength**: 10 rounds (default)
- **Storage**: Never store plain text passwords
- **Validation**: Compare hashed values

### Token Security
- **Algorithm**: HMAC-SHA256
- **Secret Key**: Configurable via environment variable
- **Expiration**: 24 hours (configurable)
- **Storage**: Browser localStorage (frontend)
- **Transmission**: Authorization header (Bearer token)

## UI Design - Authentication Module

### Login Screen Design

#### Layout Structure
```
┌─────────────────────────────────────────────────────────┐
│                                                         │
│  ┌──────────────────┐  ┌──────────────────┐           │
│  │                  │  │                  │           │
│  │  LEFT PANEL      │  │  RIGHT PANEL     │           │
│  │  (Branding)      │  │  (Login Form)    │           │
│  │                  │  │                  │           │
│  │  - Brand Icon    │  │  - Welcome Back  │           │
│  │  - Ai Nexus      │  │  - Username      │           │
│  │  - Subtitle      │  │  - Password      │           │
│  │  - Features      │  │  - Submit Button │           │
│  │                  │  │  - Demo Creds    │           │
│  │                  │  │                  │           │
│  └──────────────────┘  └──────────────────┘           │
│                                                         │
└─────────────────────────────────────────────────────────┘
```

#### Color Scheme
- **Background**: Animated gradient shapes (coral, teal, orange)
- **Left Panel**: Coral to Teal gradient (#FF6B6B → #4ECDC4)
- **Right Panel**: White background
- **Submit Button**: Purple gradient (#667eea → #764ba2)
- **Error Message**: Coral gradient background

#### Components
1. **Brand Icon**: Custom SVG with gradient fill
2. **Feature Highlights**: 3 items with icons and hover effects
3. **Login Form**: Username and password with icons
4. **Demo Credentials**: 2 cards (ADMIN coral, USER teal)
5. **Floating Shapes**: 3 animated gradient circles with blur

### Navigation Bar Design (Post-Login)

#### Layout
```
┌─────────────────────────────────────────────────────────┐
│  Ai Nexus Asset Management  │  Dashboard  Employees    │
│                              │  Assets  Assignments     │
│                              │                          │
│                              │  [User Name]  [ADMIN]    │
│                              │  [Logout]                │
└─────────────────────────────────────────────────────────┘
```

#### Styling
- **Background**: Purple gradient (#667eea → #764ba2)
- **Brand**: White text, 1.6rem, weight 700
- **Links**: White with hover effects
- **User Info**: Glassmorphism card
- **Role Badge**: Gradient (coral for ADMIN, teal for USER)
- **Logout Button**: Coral gradient

---

# MODULE 2: Asset Management Design

## Module Architecture

### Components
1. **Frontend Components**
   - Dashboard.js - Metrics display
   - EmployeeList.js - Employee management
   - AssetList.js - Asset management
   - AssignmentList.js - Assignment management
   - Navigation.js - Main navigation
   - LoadingSpinner.js - Loading states
   - Notification.js - Success/error messages

2. **Backend Components**
   - EmployeeController.java - Employee API
   - AssetController.java - Asset API
   - AssetAssignmentController.java - Assignment API
   - EmployeeService.java - Employee business logic
   - AssetService.java - Asset business logic
   - AssetAssignmentService.java - Assignment business logic
   - Repositories - Data access layer

3. **Database**
   - employees table
   - assets table
   - asset_assignments table

## Database Schema

### Entity Relationship Diagram
```
┌──────────────┐         ┌────────────────────┐         ┌──────────────┐
│   Employee   │         │  AssetAssignment   │         │    Asset     │
├──────────────┤         ├────────────────────┤         ├──────────────┤
│ id (PK)      │◄───────┤ employee_id (FK)   │         │ id (PK)      │
│ first_name   │         │ asset_id (FK)      ├────────►│ asset_tag    │
│ last_name    │         │ assigned_date      │         │ name         │
│ email (UQ)   │         │ return_date        │         │ category     │
│ department   │         │ notes              │         │ brand        │
│ designation  │         │ status             │         │ model        │
│ joining_date │         └────────────────────┘         │ serial_number│
│ status       │                                        │ purchase_date│
└──────────────┘                                        │ purchase_price│
                                                        │ status       │
                                                        └──────────────┘

┌──────────────┐
│     User     │  (Module 1)
├──────────────┤
│ id (PK)      │
│ username (UQ)│
│ password     │
│ full_name    │
│ role         │
│ active       │
│ created_at   │
│ last_login   │
└──────────────┘
```

### Table Definitions

#### employees
| Column        | Type         | Constraints                    |
|---------------|--------------|--------------------------------|
| id            | BIGSERIAL    | PRIMARY KEY                    |
| first_name    | VARCHAR(100) | NOT NULL                       |
| last_name     | VARCHAR(100) | NOT NULL                       |
| email         | VARCHAR(255) | NOT NULL, UNIQUE               |
| department    | VARCHAR(100) |                                |
| designation   | VARCHAR(100) |                                |
| joining_date  | DATE         |                                |
| status        | VARCHAR(20)  | DEFAULT 'ACTIVE'               |

#### assets
| Column         | Type         | Constraints                    |
|----------------|--------------|--------------------------------|
| id             | BIGSERIAL    | PRIMARY KEY                    |
| asset_tag      | VARCHAR(50)  | NOT NULL, UNIQUE               |
| name           | VARCHAR(200) | NOT NULL                       |
| category       | VARCHAR(50)  |                                |
| brand          | VARCHAR(100) |                                |
| model          | VARCHAR(100) |                                |
| serial_number  | VARCHAR(100) |                                |
| purchase_date  | DATE         |                                |
| purchase_price | DECIMAL(10,2)|                                |
| status         | VARCHAR(20)  | DEFAULT 'AVAILABLE'            |

#### asset_assignments
| Column        | Type         | Constraints                    |
|---------------|--------------|--------------------------------|
| id            | BIGSERIAL    | PRIMARY KEY                    |
| employee_id   | BIGINT       | FOREIGN KEY → employees(id)    |
| asset_id      | BIGINT       | FOREIGN KEY → assets(id)       |
| assigned_date | DATE         | NOT NULL                       |
| return_date   | DATE         |                                |
| notes         | TEXT         |                                |
| status        | VARCHAR(20)  | DEFAULT 'ACTIVE'               |

#### users (Module 1)
| Column        | Type         | Constraints                    |
|---------------|--------------|--------------------------------|
| id            | BIGSERIAL    | PRIMARY KEY                    |
| username      | VARCHAR(50)  | NOT NULL, UNIQUE               |
| password      | VARCHAR(255) | NOT NULL (BCrypt hashed)       |
| full_name     | VARCHAR(100) | NOT NULL                       |
| role          | VARCHAR(20)  | NOT NULL (ADMIN or USER)       |
| active        | BOOLEAN      | DEFAULT TRUE                   |
| created_at    | TIMESTAMP    | NOT NULL                       |
| last_login    | TIMESTAMP    |                                |

### Indexes
- `idx_employee_email` on employees(email)
- `idx_employee_status` on employees(status)
- `idx_asset_tag` on assets(asset_tag)
- `idx_asset_status` on assets(status)
- `idx_assignment_employee` on asset_assignments(employee_id)
- `idx_assignment_asset` on asset_assignments(asset_id)
- `idx_assignment_status` on asset_assignments(status)
- `idx_user_username` on users(username)

## Backend Package Structure
```
com.company.asset
├── AssetManagementApplication.java
│
├── controller (Module 1 & 2)
│   ├── AuthController.java          (Module 1)
│   ├── EmployeeController.java      (Module 2)
│   ├── AssetController.java         (Module 2)
│   └── AssetAssignmentController.java (Module 2)
│
├── service (Module 1 & 2)
│   ├── AuthService.java             (Module 1)
│   ├── EmployeeService.java         (Module 2)
│   ├── AssetService.java            (Module 2)
│   └── AssetAssignmentService.java  (Module 2)
│
├── repository (Module 1 & 2)
│   ├── UserRepository.java          (Module 1)
│   ├── EmployeeRepository.java      (Module 2)
│   ├── AssetRepository.java         (Module 2)
│   └── AssetAssignmentRepository.java (Module 2)
│
├── model (Module 1 & 2)
│   ├── User.java                    (Module 1)
│   ├── Employee.java                (Module 2)
│   ├── Asset.java                   (Module 2)
│   └── AssetAssignment.java         (Module 2)
│
├── dto (Module 1)
│   ├── LoginRequest.java
│   └── LoginResponse.java
│
├── security (Module 1)
│   ├── JwtUtil.java
│   ├── JwtAuthenticationFilter.java
│   └── SecurityConfig.java
│
└── config
    ├── CorsConfig.java
    └── DataInitializer.java         (Module 1 & 2)
```

## REST API Endpoints

### Module 1: Authentication Endpoints
| Method | Endpoint              | Description                | Access      |
|--------|-----------------------|----------------------------|-------------|
| POST   | /api/auth/login       | Login and get JWT token    | Public      |
| POST   | /api/auth/logout      | Logout (client-side)       | Public      |

### Module 2: Employee Endpoints
| Method | Endpoint              | Description                | Access      |
|--------|-----------------------|----------------------------|-------------|
| GET    | /api/employees        | Get all employees          | ADMIN, USER |
| GET    | /api/employees/{id}   | Get employee by ID         | ADMIN, USER |
| POST   | /api/employees        | Create new employee        | ADMIN only  |
| PUT    | /api/employees/{id}   | Update employee            | ADMIN only  |
| DELETE | /api/employees/{id}   | Delete employee            | ADMIN only  |

### Module 2: Asset Endpoints
| Method | Endpoint              | Description                | Access      |
|--------|-----------------------|----------------------------|-------------|
| GET    | /api/assets           | Get all assets             | ADMIN, USER |
| GET    | /api/assets/{id}      | Get asset by ID            | ADMIN, USER |
| POST   | /api/assets           | Create new asset           | ADMIN only  |
| PUT    | /api/assets/{id}      | Update asset               | ADMIN only  |
| DELETE | /api/assets/{id}      | Delete asset               | ADMIN only  |

### Module 2: Assignment Endpoints
| Method | Endpoint                          | Description                    | Access      |
|--------|-----------------------------------|--------------------------------|-------------|
| GET    | /api/assignments                  | Get all assignments            | ADMIN, USER |
| POST   | /api/assignments                  | Create new assignment          | ADMIN only  |
| PUT    | /api/assignments/{id}/return      | Mark assignment as returned    | ADMIN only  |
| GET    | /api/assignments/employee/{id}    | Get assignments by employee    | ADMIN, USER |

## Frontend Component Structure
```
src/
├── App.js                           (Main app with routing)
├── App.css                          (Global styles)
├── index.js
├── index.css
│
├── context/                         (Module 1)
│   └── AuthContext.js               - Authentication state management
│
├── components/
│   ├── Login.js                     (Module 1)
│   ├── Login.css
│   ├── Navigation.js                (Module 1 & 2)
│   ├── Navigation.css
│   ├── Dashboard.js                 (Module 2)
│   ├── Dashboard.css
│   ├── EmployeeList.js              (Module 2)
│   ├── EmployeeList.css
│   ├── AssetList.js                 (Module 2)
│   ├── AssetList.css
│   ├── AssignmentList.js            (Module 2)
│   ├── AssignmentList.css
│   ├── LoadingSpinner.js            (Shared)
│   ├── LoadingSpinner.css
│   ├── Notification.js              (Shared)
│   └── Notification.css
│
└── services/
    └── api.js                       (Module 2 - API client)
```

## UI Design System

### Design Principles
1. **Modern Aesthetics**: Gradient backgrounds, glassmorphism, smooth animations
2. **Role-Based UI**: Dynamic interface adapts based on user permissions
3. **Consistency**: Unified color scheme and design patterns across all pages
4. **Responsiveness**: Fully responsive design for desktop, tablet, and mobile
5. **Accessibility**: Clear visual hierarchy and intuitive navigation

### Color Palette

#### Primary Colors
- **Purple Gradient**: `linear-gradient(135deg, #667eea 0%, #764ba2 100%)`
  - Used for: Navigation bar, buttons, login background, table headers
  
#### Accent Colors
- **Coral Gradient**: `linear-gradient(135deg, #FF6B6B 0%, #FF8E53 100%)`
  - Used for: ADMIN role badges, logout button, error states
  
- **Teal Gradient**: `linear-gradient(135deg, #4ECDC4 0%, #44A08D 100%)`
  - Used for: USER role badges, success states, feature highlights
  
- **Pink Accent**: `#f093fb`
  - Used for: Background gradient accents, hover effects

#### Neutral Colors
- **White**: `#ffffff` with varying opacity (95%, 90%, 85%)
  - Used for: Cards, modals, form backgrounds with glassmorphism
  
- **Dark Text**: `#2c3e50`
  - Used for: Primary text, headings
  
- **Gray Text**: `#495057`, `#666`, `#7f8c8d`
  - Used for: Secondary text, labels, placeholders

### Typography
- **Primary Font**: System font stack (San Francisco, Segoe UI, Roboto, etc.)
- **Headings**: 
  - H1: 48px, weight 800, letter-spacing 2px
  - H2: 32px, weight 700, letter-spacing -0.5px
  - H3: 22px, weight 700
- **Body Text**: 14-16px, weight 400-600
- **Labels**: 13-14px, weight 600, uppercase with letter-spacing

### Glassmorphism Effects
```css
background: rgba(255, 255, 255, 0.95);
backdrop-filter: blur(10px);
box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
border-radius: 16-20px;
```

### Animation Principles
- **Easing**: `cubic-bezier(0.4, 0, 0.2, 1)` for smooth transitions
- **Duration**: 0.3s for most interactions, 0.5s for page loads
- **Hover Effects**: `translateY(-2px)` with enhanced shadows
- **Loading States**: Spinning animations with gradient borders

## UI Components - Detailed Design

### Module 1: Login Component
**File**: `Login.js`, `Login.css`

**Layout**: Split-screen (50/50)

**Left Panel**:
- Gradient background (coral to teal)
- Custom SVG brand icon (120px, animated pulse)
- "Ai Nexus" title (48px, weight 800, white)
- "Asset Management System" subtitle (18px, white)
- 3 feature highlights with icons and hover effects
- Animated floating shapes (3 circles with blur)

**Right Panel**:
- White background
- "Welcome Back" heading with gradient text
- "Sign in to access your dashboard" subtitle
- Username field with user icon (👤)
- Password field with key icon (🔑)
- Gradient submit button with arrow icon
- Loading spinner on submit
- Error message with shake animation
- Demo credentials section (2 cards)

**Responsive**: Stacks vertically on mobile (<968px)

### Module 1: Navigation Component
**File**: `Navigation.js`, `Navigation.css`

**Layout**: Horizontal bar with 3 sections

**Sections**:
1. Brand: "Ai Nexus Asset Management" (left)
2. Links: Dashboard, Employees, Assets, Assignments (center)
3. User Info: Name, role badge, logout button (right)

**Styling**:
- Purple gradient background
- Glassmorphism user info card
- Gradient role badges (coral/teal)
- Hover effects on links
- Active state with glassmorphism

**Responsive**: Stacks vertically on mobile

### Module 2: Dashboard Component
**File**: `Dashboard.js`, `Dashboard.css`

**Layout**: Header + 4-column grid

**Header**:
- White card with glassmorphism
- "Ai Nexus Asset Management System" title (animated gradient)
- "Dashboard" subtitle

**Metrics Grid**:
- 4 cards (auto-fit, min 280px)
- Each card: icon (56px), title, value (42px)
- Colored left border (6px)
- Hover: lift 8px + scale 1.02

**Metrics**:
1. Total Employees (green, 👥)
2. Total Assets (blue, 💼)
3. Assigned Assets (orange, ✓)
4. Available Assets (purple, ○)

### Module 2: EmployeeList Component
**File**: `EmployeeList.js`, `EmployeeList.css`

**Layout**: Header + Filters + Table + Modals

**Header**:
- Title (32px, weight 700)
- "Add Employee" button (ADMIN only, green gradient)

**Filters**:
- Gradient background card
- Status dropdown (All, Active, Inactive)
- Department dropdown (All, + dynamic)

**Table**:
- Gradient purple header
- Columns: First Name, Last Name, Email, Department, Designation, Status, Actions (ADMIN only)
- Status badges with gradients
- Hover: scale 1.01 + shadow
- Edit/Delete buttons (ADMIN only)

**Modals**:
- Add/Edit form with glassmorphism
- Delete confirmation

**Role-Based**:
- USER: No Add button, no Actions column, no Edit/Delete buttons

### Module 2: AssetList Component
**File**: `AssetList.js`, `AssetList.css`

**Layout**: Header + Filters + Table + Modals

**Header**:
- Title (32px, weight 700)
- "Add Asset" button (ADMIN only, blue gradient)

**Filters**:
- Gradient background card
- Status dropdown (All, Available, Assigned, Maintenance, Retired)
- Category dropdown (All, Laptop, Monitor, Phone, etc.)

**Table**:
- Gradient purple header
- Columns: Asset Tag, Name, Category, Brand, Model, Status, Actions (ADMIN only)
- Status badges with gradients
- Hover: scale 1.01 + shadow
- Edit/Delete buttons (ADMIN only)

**Modals**:
- Add/Edit form with glassmorphism
- Delete confirmation

**Role-Based**:
- USER: No Add button, no Actions column, no Edit/Delete buttons

### Module 2: AssignmentList Component
**File**: `AssignmentList.js`, `AssignmentList.css`

**Layout**: Header + Table + Modals

**Header**:
- Title (32px, weight 700)
- "Assign Asset" button (ADMIN only, orange gradient)

**Table**:
- Gradient purple header
- Columns: Employee, Asset, Assigned Date, Return Date, Status, Actions (ADMIN only)
- Status badges (Active green, Returned blue)
- Hover: scale 1.01 + shadow
- Return button (ADMIN only, purple gradient)

**Modals**:
- Assign form with glassmorphism
- Employee dropdown (ACTIVE only)
- Asset dropdown (AVAILABLE only)
- Notes textarea

**Role-Based**:
- USER: No Assign button, no Actions column, no Return button

## Configuration

### Application Properties (application.yml)
```yaml
spring:
  application:
    name: ai-nexus-asset-management
  datasource:
    url: ${SPRING_DATASOURCE_URL:jdbc:postgresql://localhost:5432/assetdb}
    username: ${SPRING_DATASOURCE_USERNAME:assetuser}
    password: ${SPRING_DATASOURCE_PASSWORD:assetpass}
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: false
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
        format_sql: true

server:
  port: 8080

# JWT Configuration (Module 1)
jwt:
  secret: ${JWT_SECRET:ainexus-asset-management-secret-key-change-in-production}
  expiration: ${JWT_EXPIRATION:86400000}  # 24 hours in milliseconds

springdoc:
  api-docs:
    path: /api-docs
  swagger-ui:
    path: /swagger-ui.html
```

### Docker Compose Configuration
```yaml
version: '3.8'

services:
  postgres:
    image: postgres:15-alpine
    environment:
      POSTGRES_DB: assetdb
      POSTGRES_USER: assetuser
      POSTGRES_PASSWORD: assetpass
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data

  backend:
    build: ./backend
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/assetdb
      SPRING_DATASOURCE_USERNAME: assetuser
      SPRING_DATASOURCE_PASSWORD: assetpass
      JWT_SECRET: your-production-secret-key
    ports:
      - "8080:8080"
    depends_on:
      - postgres

  frontend:
    build: ./frontend
    ports:
      - "3000:80"
    depends_on:
      - backend

volumes:
  postgres_data:
```

## Module Integration

### How Modules Work Together

1. **User Authentication** (Module 1)
   - User logs in via Login component
   - Backend validates credentials
   - JWT token generated and returned
   - Token stored in browser localStorage
   - User redirected to Dashboard

2. **Protected Access** (Module 1 → Module 2)
   - All Module 2 pages require authentication
   - AuthContext provides user info and role
   - Navigation displays user name and role badge
   - UI components check role via `isAdmin()` function

3. **API Requests** (Module 2 → Module 1)
   - Every API request includes JWT token in header
   - Backend validates token on each request
   - Backend checks user role for authorization
   - Response based on user permissions

4. **Role-Based Rendering** (Module 1 + Module 2)
   - Components import `useAuth` hook
   - Check `isAdmin()` before rendering action buttons
   - Conditionally render Actions column
   - Adjust table colspan dynamically

### Data Flow Example: Creating an Employee

```
1. ADMIN user clicks "Add Employee" button (Module 2 UI)
   ↓
2. Modal opens with form (Module 2 UI)
   ↓
3. User fills form and submits (Module 2 UI)
   ↓
4. Frontend sends POST /api/employees with JWT token (Module 2 → Module 1)
   ↓
5. Backend validates JWT token (Module 1)
   ↓
6. Backend checks user role = ADMIN (Module 1)
   ↓
7. Backend processes request (Module 2)
   ↓
8. Backend returns success response (Module 2 → Module 1)
   ↓
9. Frontend displays success notification (Module 2 UI)
   ↓
10. Employee list refreshes (Module 2 UI)
```

### Data Flow Example: USER Attempting to Create

```
1. USER user views employee list (Module 2 UI)
   ↓
2. "Add Employee" button is hidden (Module 1 + Module 2 UI)
   ↓
3. If USER somehow sends POST request (Module 2 → Module 1)
   ↓
4. Backend validates JWT token (Module 1)
   ↓
5. Backend checks user role = USER (Module 1)
   ↓
6. Backend returns 403 Forbidden (Module 1)
   ↓
7. Frontend displays error message (Module 2 UI)
```

---

**Document Version**: 2.0  
**Last Updated**: February 2026  
**Status**: Complete - All Design Specifications Defined
