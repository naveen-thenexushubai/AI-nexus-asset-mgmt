# Ai Nexus Asset Management System - Requirements

## Overview
A scalable, role-based asset management application for software companies to track company assets, employees, and asset assignments. The system is built as a unified application with two main modules: **Authentication & Authorization** for secure access control, and **Asset Management** for core business operations. Designed to support 25 employees initially and scale as the company grows.

## System Modules

### Module 1: Authentication & Authorization
Provides secure user authentication and role-based access control throughout the application.

**Key Features:**
- JWT-based authentication with BCrypt password hashing
- Two user roles: ADMIN (full access) and USER (read-only)
- Role-based UI rendering (dynamic interface based on permissions)
- Secure API endpoint protection
- Modern gradient-based login interface

### Module 2: Asset Management
Core business functionality for tracking employees, assets, and assignments.

**Key Features:**
- Employee management (CRUD operations)
- Asset management (CRUD operations)
- Asset assignment and return workflows
- Real-time dashboard with metrics
- Advanced filtering and search capabilities

## System Branding
- **Company Name**: Ai Nexus
- **Application Name**: Ai Nexus Asset Management System
- **Design Theme**: Modern gradient-based UI with glassmorphism effects
- **Primary Colors**: Purple-Violet gradient (#667eea → #764ba2)
- **Accent Colors**: Coral (#FF6B6B → #FF8E53), Teal (#4ECDC4 → #44A08D), Pink (#f093fb)

## Technology Stack
- **Backend**: Java 17+ with Spring Boot 3.2.x
- **Frontend**: React 18.x with React Router
- **Database**: PostgreSQL 15
- **Authentication**: JWT (JSON Web Tokens) with BCrypt password hashing
- **Security**: Spring Security with role-based access control (RBAC)
- **Deployment**: Docker with Docker Compose

---

# MODULE 1: Authentication & Authorization

## Module Overview
The Authentication & Authorization module provides secure access control for the entire application. It implements JWT-based authentication with two distinct user roles (ADMIN and USER), each with different permission levels. The module includes a modern, gradient-based login interface and role-based UI rendering throughout the application.

## User Roles

### ADMIN Role - Full Access
**Description**: System administrators with complete control over all features

**Permissions:**
- ✅ Create, read, update, and delete employees
- ✅ Create, read, update, and delete assets
- ✅ Assign assets to employees
- ✅ Process asset returns
- ✅ View all dashboard metrics
- ✅ Access all filtering and search features

**UI Behavior:**
- All action buttons visible (Add, Edit, Delete, Assign, Return)
- Actions column displayed in all tables
- Full access to all forms and modals
- Coral gradient role badge (#FF6B6B → #FF8E53)

**API Access:**
- GET, POST, PUT, DELETE on all endpoints
- Full CRUD operations on all resources

### USER Role - Read-Only Access
**Description**: Standard users with view-only access to all data

**Permissions:**
- ✅ View all employees
- ✅ View all assets
- ✅ View all assignments
- ✅ View dashboard metrics
- ✅ Access all filtering and search features
- ❌ Cannot create, edit, or delete any records
- ❌ Cannot assign or return assets

**UI Behavior:**
- No action buttons displayed
- Actions column completely hidden in tables
- Forms and modals not accessible
- Teal gradient role badge (#4ECDC4 → #44A08D)

**API Access:**
- GET only on all endpoints
- POST, PUT, DELETE return 403 Forbidden

## User Stories - Authentication & Authorization

### AUTH-1: User Login
**As a** system user  
**I want to** log in with my credentials  
**So that** I can securely access the system

**Acceptance Criteria:**
- AUTH-1.1: Users must log in with username and password on a modern, gradient-based login screen
- AUTH-1.2: System supports two roles: ADMIN and USER
- AUTH-1.3: Passwords are securely hashed using BCrypt and stored
- AUTH-1.4: JWT tokens are used for session management
- AUTH-1.5: Tokens expire after 24 hours
- AUTH-1.6: Users can log out to end their session
- AUTH-1.7: Login screen displays "Ai Nexus" branding with custom icon
- AUTH-1.8: Login screen shows demo credentials for both roles
- AUTH-1.9: Login screen features split-screen design with brand information
- AUTH-1.10: Login screen includes animated floating shapes background
- AUTH-1.11: Successful login redirects to dashboard
- AUTH-1.12: Failed login displays error message with shake animation

### AUTH-2: Role-Based Access Control
**As a** system administrator  
**I want to** control what users can do based on their role  
**So that** I can maintain data integrity and security

**Acceptance Criteria:**
- AUTH-2.1: ADMIN role has full access (create, read, update, delete)
- AUTH-2.2: USER role has read-only access (view only)
- AUTH-2.3: All API endpoints are protected and require authentication
- AUTH-2.4: GET requests are accessible to both ADMIN and USER roles
- AUTH-2.5: POST, PUT, DELETE requests are restricted to ADMIN role only
- AUTH-2.6: Unauthorized access attempts return 403 Forbidden with appropriate error messages
- AUTH-2.7: User's role is displayed in the navigation bar with gradient badge
- AUTH-2.8: ADMIN role badge displays with coral gradient (#FF6B6B → #FF8E53)
- AUTH-2.9: USER role badge displays with teal gradient (#4ECDC4 → #44A08D)
- AUTH-2.10: Actions column in tables is completely hidden for USER role
- AUTH-2.11: Add/Edit/Delete buttons are hidden for USER role
- AUTH-2.12: Assign/Return buttons are hidden for USER role
- AUTH-2.13: UI dynamically adjusts table colspan based on user role

### AUTH-3: Session Management
**As a** system user  
**I want to** have my session managed securely  
**So that** my access is protected

**Acceptance Criteria:**
- AUTH-3.1: JWT token is stored securely in browser localStorage
- AUTH-3.2: Token is included in Authorization header for all API requests
- AUTH-3.3: Token is validated on every API request
- AUTH-3.4: Expired tokens automatically log out the user
- AUTH-3.5: Logout removes token from localStorage
- AUTH-3.6: User information is displayed in navigation bar
- AUTH-3.7: Session persists across browser refreshes until token expires

## Default System Users

The system includes two pre-configured users for immediate access:

### Admin User
- **Username**: admin
- **Password**: admin123
- **Role**: ADMIN
- **Full Name**: System Administrator
- **Access**: Full CRUD operations on all resources

### Demo User
- **Username**: user
- **Password**: user123
- **Role**: USER
- **Full Name**: Demo User
- **Access**: Read-only access to all resources

**⚠️ Security Note**: These default credentials should be changed in production environments.

---

# MODULE 2: Asset Management

## Module Overview
The Asset Management module provides core business functionality for tracking employees, company assets, and asset assignments. It includes comprehensive CRUD operations, workflow management for asset assignments and returns, real-time dashboard metrics, and advanced filtering capabilities. All features respect the role-based permissions defined in Module 1.

## User Stories - Asset Management

### ASSET-1: Employee Management
**As an** ADMIN user  
**I want to** manage employee records  
**So that** I can track who works at the company and their details

**As a** USER  
**I want to** view employee records  
**So that** I can see who works at the company

**Acceptance Criteria:**
- ASSET-1.1: ADMIN can create a new employee with first name, last name, email, department, designation, and joining date
- ASSET-1.2: Both ADMIN and USER can view a list of all employees
- ASSET-1.3: ADMIN can update employee information
- ASSET-1.4: ADMIN can mark an employee as inactive (soft delete)
- ASSET-1.5: Email addresses must be unique across all employees
- ASSET-1.6: Employee status can be ACTIVE or INACTIVE
- ASSET-1.7: USER role cannot see Add, Edit, or Delete buttons in the UI
- ASSET-1.8: USER role receives 403 Forbidden when attempting write operations via API
- ASSET-1.9: Employee list displays in a table with gradient header
- ASSET-1.10: Employee table includes filters for status and department
- ASSET-1.11: Employee forms include validation with error messages
- ASSET-1.12: Delete operation requires confirmation dialog

### ASSET-2: Asset Management
**As an** ADMIN user  
**I want to** manage company assets  
**So that** I can track all hardware and software resources

**As a** USER  
**I want to** view company assets  
**So that** I can see what resources are available

**Acceptance Criteria:**
- ASSET-2.1: ADMIN can create a new asset with asset tag, name, category, brand, model, serial number, purchase date, and purchase price
- ASSET-2.2: Both ADMIN and USER can view a list of all assets
- ASSET-2.3: ADMIN can update asset information
- ASSET-2.4: ADMIN can delete an asset
- ASSET-2.5: Asset tag must be unique across all assets
- ASSET-2.6: Asset categories include: LAPTOP, MONITOR, PHONE, LICENSE, KEYBOARD, MOUSE, HEADSET, OTHER
- ASSET-2.7: Asset status can be: AVAILABLE, ASSIGNED, MAINTENANCE, RETIRED
- ASSET-2.8: USER role cannot see Add, Edit, or Delete buttons in the UI
- ASSET-2.9: USER role receives 403 Forbidden when attempting write operations via API
- ASSET-2.10: Asset list displays in a table with gradient header
- ASSET-2.11: Asset table includes filters for status and category
- ASSET-2.12: Asset forms include validation with error messages
- ASSET-2.13: Delete operation requires confirmation dialog

### ASSET-3: Asset Assignment
**As an** ADMIN user  
**I want to** assign assets to employees  
**So that** I can track who has which company resources

**As a** USER  
**I want to** view asset assignments  
**So that** I can see who has which resources

**Acceptance Criteria:**
- ASSET-3.1: ADMIN can assign an available asset to an active employee
- ASSET-3.2: Both ADMIN and USER can view all current asset assignments
- ASSET-3.3: Both ADMIN and USER can view assignment history for a specific employee
- ASSET-3.4: Both ADMIN and USER can view assignment history for a specific asset
- ASSET-3.5: When an asset is assigned, its status automatically changes to ASSIGNED
- ASSET-3.6: ADMIN can record notes with each assignment
- ASSET-3.7: Assignment records include assigned date and status (ACTIVE or RETURNED)
- ASSET-3.8: USER role cannot see Assign Asset button in the UI
- ASSET-3.9: USER role receives 403 Forbidden when attempting to create assignments via API
- ASSET-3.10: Assignment form shows only AVAILABLE assets in dropdown
- ASSET-3.11: Assignment form shows only ACTIVE employees in dropdown
- ASSET-3.12: Assignment list displays in a table with gradient header

### ASSET-4: Asset Return
**As an** ADMIN user  
**I want to** process asset returns  
**So that** I can track when employees return company resources

**As a** USER  
**I want to** view asset return history  
**So that** I can see when assets were returned

**Acceptance Criteria:**
- ASSET-4.1: ADMIN can mark an assignment as returned
- ASSET-4.2: When an asset is returned, its status automatically changes to AVAILABLE
- ASSET-4.3: Return date is automatically recorded
- ASSET-4.4: Assignment status changes to RETURNED
- ASSET-4.5: USER role cannot see Return Asset button in the UI
- ASSET-4.6: USER role receives 403 Forbidden when attempting to return assets via API
- ASSET-4.7: Return operation updates both assignment and asset records atomically
- ASSET-4.8: Returned assignments remain visible in assignment history

### ASSET-5: Dashboard and Reporting
**As a** system user (ADMIN or USER)  
**I want to** view key metrics at a glance  
**So that** I can understand the current state of assets and employees

**Acceptance Criteria:**
- ASSET-5.1: Dashboard displays "Ai Nexus Asset Management System" title with gradient animation
- ASSET-5.2: Dashboard displays total number of employees
- ASSET-5.3: Dashboard displays total number of assets
- ASSET-5.4: Dashboard displays number of currently assigned assets
- ASSET-5.5: Dashboard displays number of available assets
- ASSET-5.6: Dashboard updates in real-time when data changes
- ASSET-5.7: Both ADMIN and USER roles have full access to dashboard metrics
- ASSET-5.8: Dashboard uses modern card-based layout with glassmorphism effects
- ASSET-5.9: Each metric card has a colored left border and emoji icon
- ASSET-5.10: Metric cards have hover effects (lift and scale)

### ASSET-6: Search and Filter
**As a** system user (ADMIN or USER)  
**I want to** search and filter assets and employees  
**So that** I can quickly find specific records

**Acceptance Criteria:**
- ASSET-6.1: Both ADMIN and USER can filter assets by status
- ASSET-6.2: Both ADMIN and USER can filter assets by category
- ASSET-6.3: Both ADMIN and USER can filter employees by department
- ASSET-6.4: Both ADMIN and USER can filter employees by status
- ASSET-6.5: Filters are accessible to all authenticated users regardless of role
- ASSET-6.6: Filters update the table view in real-time
- ASSET-6.7: Filter dropdowns have modern styling with gradients

---

# Non-Functional Requirements

## Performance
- NFR-1: System should support at least 1000 employees without performance degradation
- NFR-2: System should support at least 5000 assets without performance degradation
- NFR-3: API response time should be under 500ms for standard queries
- NFR-4: Dashboard should load within 2 seconds

## Scalability
- NFR-5: Database schema should support horizontal scaling
- NFR-6: Application should be containerized for easy deployment
- NFR-7: System should handle concurrent users (at least 10 simultaneous users)

## Security
- NFR-8: All API endpoints should validate input data
- NFR-9: Database credentials should be configurable via environment variables
- NFR-10: Email addresses should be validated before storage
- NFR-11: User passwords must be hashed using BCrypt
- NFR-12: JWT tokens must be used for authentication
- NFR-13: API endpoints must require authentication
- NFR-14: Role-based access control must be enforced on all endpoints
- NFR-15: JWT secret key must be configurable via environment variable
- NFR-16: Tokens must expire after configurable time period (default 24 hours)

## Usability
- NFR-17: UI should be responsive and work on desktop, tablet, and mobile browsers
- NFR-18: Forms should provide clear validation messages with animations
- NFR-19: Navigation should be intuitive with clear menu structure and gradient styling
- NFR-20: UI should use modern design principles (gradients, glassmorphism, smooth animations)
- NFR-21: Color scheme should be consistent across all pages
- NFR-22: Interactive elements should have hover effects and transitions
- NFR-23: Loading states should display spinners with smooth animations
- NFR-24: Error messages should be visually distinct with appropriate colors

## Design and Branding
- NFR-25: Application must display "Ai Nexus" branding consistently
- NFR-26: Primary gradient must be purple-violet (#667eea → #764ba2)
- NFR-27: Accent colors must include coral, teal, and pink gradients
- NFR-28: Background must use gradient with subtle radial overlays
- NFR-29: Cards and modals must use glassmorphism effects (backdrop blur + transparency)
- NFR-30: Buttons must use gradient backgrounds with hover animations
- NFR-31: Navigation bar must use gradient matching login screen
- NFR-32: Status badges must use gradient backgrounds
- NFR-33: Table headers must use gradient backgrounds
- NFR-34: All animations must be smooth with cubic-bezier easing

## Maintainability
- NFR-35: Code should follow standard Java and React best practices
- NFR-36: API should be documented with Swagger/OpenAPI
- NFR-37: Database migrations should be handled automatically by JPA
- NFR-38: Components should be modular and reusable
- NFR-39: CSS should use consistent naming conventions

---

# System Integration

## Module Integration
The two modules work together seamlessly:

1. **Authentication Module** protects all Asset Management features
2. **Asset Management Module** respects role-based permissions from Authentication Module
3. **UI Components** dynamically render based on user role
4. **API Endpoints** enforce role-based access control
5. **Navigation** displays user information and role badge
6. **All Pages** require authentication before access

## Data Flow
```
User Login (Module 1)
    ↓
JWT Token Generated
    ↓
Token Stored in Browser
    ↓
User Accesses Asset Management Features (Module 2)
    ↓
Token Sent with Every API Request
    ↓
Backend Validates Token & Role
    ↓
Response Based on User Permissions
    ↓
UI Renders Based on User Role
```

---

# Out of Scope (Future Enhancements)

## Authentication Module Enhancements
- Two-factor authentication (2FA)
- Password reset functionality
- User registration (admin creates users)
- Password change functionality
- User profile management
- Remember me functionality
- Social login (Google, Microsoft)

## Asset Management Module Enhancements
- Email notifications for assignments
- Asset maintenance scheduling
- Barcode/QR code scanning
- Native mobile application
- Advanced reporting and analytics
- Asset depreciation tracking
- Multi-tenant support
- Audit logging
- Export to CSV/Excel
- Bulk import functionality
- Asset categories customization
- Custom fields for assets
- Asset warranty tracking
- Asset location tracking

---

**Document Version**: 2.0  
**Last Updated**: February 2026  
**Status**: Complete - All Requirements Defined
