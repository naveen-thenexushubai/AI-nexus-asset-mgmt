# Role Permissions Guide - AI-Nexus Asset Management System

## Overview
The AI-Nexus Asset Management System implements role-based access control (RBAC) with two distinct user roles: **ADMIN** and **USER**. This document explains the differences and permissions for each role.

---

## 🔴 ADMIN Role - Full Access

### Description
Administrators have complete control over the system. They can perform all operations including creating, viewing, updating, and deleting records.

### Permissions

#### ✅ Dashboard
- View all metrics (total employees, total assets, assigned assets, available assets)
- Real-time data updates

#### ✅ Employee Management
- **View** all employees in the system
- **Create** new employee records
- **Edit** existing employee information
- **Delete** employees (soft delete - marks as inactive)
- **Filter** employees by status and department
- Access to "Add Employee" button
- Access to "Edit" and "Delete" buttons for each employee

#### ✅ Asset Management
- **View** all assets in the system
- **Create** new asset records
- **Edit** existing asset information
- **Delete** assets from the system
- **Filter** assets by status and category
- Access to "Add Asset" button
- Access to "Edit" and "Delete" buttons for each asset

#### ✅ Assignment Management
- **View** all asset assignments (current and historical)
- **Create** new assignments (assign assets to employees)
- **Return** assets (mark assignments as returned)
- **Filter** assignments by employee or asset
- Access to "Assign Asset" button
- Access to "Return Asset" button for active assignments

#### ✅ Authentication
- Login with admin credentials
- Logout functionality
- View own user info (name and role badge)

### Use Cases
- **System Administrators**: Manage the entire system
- **HR Managers**: Manage employee records and assignments
- **IT Managers**: Manage asset inventory and assignments
- **Department Heads**: Full control over their department's resources

### Default Admin Account
- **Username:** `admin`
- **Password:** `admin123`
- **Full Name:** System Administrator

---

## 🔵 USER Role - Read-Only Access

### Description
Regular users have view-only access to the system. They can see all information but cannot make any changes.

### Permissions

#### ✅ Dashboard
- View all metrics (total employees, total assets, assigned assets, available assets)
- Real-time data updates

#### ✅ Employee Management
- **View** all employees in the system
- **Filter** employees by status and department
- ❌ **Cannot** create new employees
- ❌ **Cannot** edit employee information
- ❌ **Cannot** delete employees
- "Add Employee" button is hidden
- "Edit" and "Delete" buttons are hidden

#### ✅ Asset Management
- **View** all assets in the system
- **Filter** assets by status and category
- ❌ **Cannot** create new assets
- ❌ **Cannot** edit asset information
- ❌ **Cannot** delete assets
- "Add Asset" button is hidden
- "Edit" and "Delete" buttons are hidden

#### ✅ Assignment Management
- **View** all asset assignments (current and historical)
- **Filter** assignments by employee or asset
- ❌ **Cannot** create new assignments
- ❌ **Cannot** return assets
- "Assign Asset" button is hidden
- "Return Asset" button is hidden

#### ✅ Authentication
- Login with user credentials
- Logout functionality
- View own user info (name and role badge)

### Use Cases
- **Regular Employees**: View their assigned assets
- **Auditors**: Review asset allocation and history
- **Viewers**: Monitor system data without modification rights
- **Stakeholders**: View reports and metrics

### Default User Account
- **Username:** `user`
- **Password:** `user123`
- **Full Name:** Demo User

---

## Permission Comparison Table

| Feature | ADMIN | USER |
|---------|-------|------|
| **Dashboard** |
| View metrics | ✅ | ✅ |
| **Employees** |
| View employees | ✅ | ✅ |
| Create employee | ✅ | ❌ |
| Edit employee | ✅ | ❌ |
| Delete employee | ✅ | ❌ |
| Filter employees | ✅ | ✅ |
| **Assets** |
| View assets | ✅ | ✅ |
| Create asset | ✅ | ❌ |
| Edit asset | ✅ | ❌ |
| Delete asset | ✅ | ❌ |
| Filter assets | ✅ | ✅ |
| **Assignments** |
| View assignments | ✅ | ✅ |
| Create assignment | ✅ | ❌ |
| Return asset | ✅ | ❌ |
| Filter assignments | ✅ | ✅ |
| **Authentication** |
| Login | ✅ | ✅ |
| Logout | ✅ | ✅ |
| View profile | ✅ | ✅ |

---

## API Endpoint Permissions

### Public Endpoints (No Authentication Required)
- `POST /api/auth/login` - Login
- `POST /api/auth/logout` - Logout

### Protected Endpoints

#### GET Requests (ADMIN and USER)
- `GET /api/employees` - List all employees
- `GET /api/employees/{id}` - Get employee by ID
- `GET /api/assets` - List all assets
- `GET /api/assets/{id}` - Get asset by ID
- `GET /api/assignments` - List all assignments
- `GET /api/assignments/employee/{id}` - Get employee assignments

#### POST/PUT/DELETE Requests (ADMIN Only)
- `POST /api/employees` - Create employee
- `PUT /api/employees/{id}` - Update employee
- `DELETE /api/employees/{id}` - Delete employee
- `POST /api/assets` - Create asset
- `PUT /api/assets/{id}` - Update asset
- `DELETE /api/assets/{id}` - Delete asset
- `POST /api/assignments` - Create assignment
- `PUT /api/assignments/{id}/return` - Return asset

---

## What Happens When USER Tries Restricted Actions?

### Frontend Behavior
- Action buttons (Add, Edit, Delete, Assign, Return) are **hidden** for USER role
- User interface adapts based on role
- Cleaner, simpler interface for read-only users

### Backend Behavior (If Attempted)
If a USER somehow attempts a restricted action (e.g., via API directly):
- **HTTP Status:** 403 Forbidden
- **Error Message:** "Access Denied" or similar
- **Action:** Request is rejected, no changes made
- **Logging:** Attempt may be logged for security monitoring

---

## Role Identification

### In the UI
- User's role is displayed in the navigation bar
- **ADMIN** badge: Red background
- **USER** badge: Gray background
- User's full name is also displayed

### In the System
- Role is stored in the database (users table)
- Role is included in JWT token claims
- Role is validated on every API request
- Spring Security enforces role-based access

---

## Security Implementation

### Authentication
- JWT (JSON Web Token) based authentication
- Tokens expire after 24 hours
- Tokens stored in browser localStorage
- Automatic logout on token expiration

### Authorization
- Spring Security with role-based access control
- Method-level security annotations
- Request-level security filters
- Automatic 403 Forbidden for unauthorized access

### Password Security
- BCrypt hashing with salt
- Passwords never stored in plain text
- Secure password comparison

---

## Testing Role Permissions

### Test as ADMIN
1. Login with `admin` / `admin123`
2. Navigate to Employees page
3. Click "Add Employee" - should work ✅
4. Click "Edit" on any employee - should work ✅
5. Click "Delete" on any employee - should work ✅
6. Repeat for Assets and Assignments

### Test as USER
1. Login with `user` / `user123`
2. Navigate to Employees page
3. "Add Employee" button should be hidden ✅
4. "Edit" and "Delete" buttons should be hidden ✅
5. Can view all employee data ✅
6. Repeat for Assets and Assignments

### Test API Directly (Advanced)
```bash
# Login as USER
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"user","password":"user123"}'

# Try to create employee (should fail with 403)
curl -X POST http://localhost:8080/api/employees \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_USER_TOKEN" \
  -d '{"firstName":"Test","lastName":"User","email":"test@company.com"}'
```

---

## Creating Additional Users

Currently, users can only be created programmatically. To add more users:

### Option 1: Modify DataInitializer.java
Add more users in the `DataInitializer` class:

```java
authService.createUser("john.doe", "password123", "John Doe", User.Role.ADMIN);
authService.createUser("jane.smith", "password123", "Jane Smith", User.Role.USER);
```

### Option 2: Direct Database Insert
```sql
INSERT INTO users (username, password, full_name, role, active, created_at)
VALUES ('newuser', '$2a$10$...', 'New User', 'USER', true, NOW());
```
Note: Password must be BCrypt hashed

### Option 3: Future Enhancement
A user management UI for ADMIN users to create/manage other users (not yet implemented).

---

## Best Practices

### For Administrators
1. Change default admin password immediately
2. Create individual admin accounts for each administrator
3. Don't share admin credentials
4. Regularly review user access
5. Monitor for unauthorized access attempts

### For Regular Users
1. Use strong passwords
2. Don't share credentials
3. Logout when finished
4. Report any suspicious activity
5. Request admin access only when necessary

### For System Security
1. Change JWT secret key in production
2. Use HTTPS in production
3. Implement password complexity requirements
4. Add password reset functionality
5. Implement account lockout after failed attempts
6. Add audit logging for all actions
7. Regular security reviews

---

## Future Enhancements

### Planned Features
- User management UI (ADMIN can create/edit users)
- Password reset functionality
- Two-factor authentication (2FA)
- More granular permissions (e.g., department-specific access)
- Audit trail for all actions
- Session management (view active sessions)
- Password complexity requirements
- Account lockout policies

### Additional Roles (Potential)
- **MANAGER**: Can manage their department only
- **VIEWER**: Can only view dashboard (no detailed data)
- **AUDITOR**: Read-only with audit trail access

---

## Troubleshooting

### "Access Denied" Error
- **Cause:** USER trying to perform ADMIN action
- **Solution:** Login with ADMIN account or request admin access

### Buttons Not Showing
- **Cause:** Logged in as USER role
- **Solution:** This is expected behavior for USER role

### Can't Login
- **Cause:** Wrong credentials or account inactive
- **Solution:** Verify credentials, check account status

### Token Expired
- **Cause:** JWT token expired (24 hours)
- **Solution:** Logout and login again

---

## Summary

The AI-Nexus Asset Management System uses a simple but effective two-role system:

- **ADMIN**: Full control - can do everything
- **USER**: View-only - can see everything but can't change anything

This ensures data integrity while allowing stakeholders to access information they need. The role-based system is enforced at both the UI level (hiding buttons) and the API level (rejecting unauthorized requests), providing defense in depth.

For most organizations:
- Give ADMIN role to: HR managers, IT managers, system administrators
- Give USER role to: Regular employees, auditors, stakeholders, viewers

This balance provides security while maintaining usability.
