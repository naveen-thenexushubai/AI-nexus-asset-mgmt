# Swagger UI Guide

## Accessing Swagger UI

Once your backend is running, access the Swagger UI at:
- **URL**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/api-docs

---

## What's New in Swagger UI

### ✨ Enhanced Documentation

1. **JWT Authentication Support**
   - "Authorize" button at the top right
   - Proper security scheme documentation
   - Bearer token authentication

2. **Role-Based Access Control (RBAC) Documentation**
   - Each endpoint shows which roles can access it
   - Clear indication of ADMIN-only vs all-user endpoints
   - 401/403 error responses documented

3. **Organized API Groups**
   - **1. Authentication** - Login and logout endpoints
   - **2. Employee Management** - Employee CRUD operations
   - **3. Asset Management** - Asset CRUD operations
   - **4. Asset Assignment Management** - Assignment operations

4. **Detailed Descriptions**
   - Default credentials provided
   - Access control information
   - Step-by-step usage instructions
   - Example requests and responses

---

## How to Use Swagger UI with Authentication

### Step 1: Login to Get JWT Token

1. Expand the **"1. Authentication"** section
2. Click on **POST /api/auth/login**
3. Click **"Try it out"**
4. Use one of the example credentials:

**Admin User (Full Access):**
```json
{
  "username": "admin",
  "password": "admin123"
}
```

**Regular User (Read-Only):**
```json
{
  "username": "user",
  "password": "user123"
}
```

5. Click **"Execute"**
6. Copy the `token` value from the response (without quotes)

### Step 2: Authorize with JWT Token

1. Click the **"Authorize"** button at the top right (🔓 icon)
2. In the "Value" field, enter: `Bearer <your-token>`
   - Example: `Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...`
   - **Important**: Include the word "Bearer" followed by a space
3. Click **"Authorize"**
4. Click **"Close"**

The lock icon should now show as locked (🔒), indicating you're authenticated.

### Step 3: Test Protected Endpoints

Now you can test any endpoint:

**For ADMIN users:**
- All GET, POST, PUT, DELETE operations work

**For USER role:**
- GET operations work (view data)
- POST, PUT, DELETE operations return 403 Forbidden

---

## API Endpoint Overview

### 1. Authentication (Public)

| Endpoint | Method | Access | Description |
|----------|--------|--------|-------------|
| `/api/auth/login` | POST | Public | Get JWT token |
| `/api/auth/logout` | POST | Authenticated | Logout (client-side) |

### 2. Employee Management

| Endpoint | Method | Access | Description |
|----------|--------|--------|-------------|
| `/api/employees` | GET | All Users | List all employees |
| `/api/employees/{id}` | GET | All Users | Get employee by ID |
| `/api/employees` | POST | ADMIN Only | Create employee |
| `/api/employees/{id}` | PUT | ADMIN Only | Update employee |
| `/api/employees/{id}` | DELETE | ADMIN Only | Delete employee |

### 3. Asset Management

| Endpoint | Method | Access | Description |
|----------|--------|--------|-------------|
| `/api/assets` | GET | All Users | List all assets |
| `/api/assets/{id}` | GET | All Users | Get asset by ID |
| `/api/assets` | POST | ADMIN Only | Create asset |
| `/api/assets/{id}` | PUT | ADMIN Only | Update asset |
| `/api/assets/{id}` | DELETE | ADMIN Only | Delete asset |

### 4. Asset Assignment Management

| Endpoint | Method | Access | Description |
|----------|--------|--------|-------------|
| `/api/assignments` | GET | All Users | List all assignments |
| `/api/assignments/employee/{id}` | GET | All Users | Get employee assignments |
| `/api/assignments` | POST | ADMIN Only | Create assignment |
| `/api/assignments/{id}/return` | PUT | ADMIN Only | Return asset |

---

## Testing Different Roles

### Test as ADMIN (Full Access)

1. Login with `admin` / `admin123`
2. Authorize with the token
3. Try creating an employee:
   - Go to **POST /api/employees**
   - Click "Try it out"
   - Enter employee data
   - Click "Execute"
   - Should return **201 Created** ✅

### Test as USER (Read-Only)

1. Logout (click Authorize, then Logout)
2. Login with `user` / `user123`
3. Authorize with the new token
4. Try viewing employees:
   - Go to **GET /api/employees**
   - Click "Try it out"
   - Click "Execute"
   - Should return **200 OK** ✅
5. Try creating an employee:
   - Go to **POST /api/employees**
   - Click "Try it out"
   - Enter employee data
   - Click "Execute"
   - Should return **403 Forbidden** ❌

---

## Common Response Codes

| Code | Meaning | When You'll See It |
|------|---------|-------------------|
| 200 | OK | Successful GET/PUT request |
| 201 | Created | Successful POST request |
| 204 | No Content | Successful DELETE request |
| 400 | Bad Request | Invalid input data |
| 401 | Unauthorized | Missing or invalid JWT token |
| 403 | Forbidden | Valid token but insufficient permissions (USER trying ADMIN operation) |
| 404 | Not Found | Resource doesn't exist |
| 500 | Server Error | Internal server error |

---

## Example Workflows

### Workflow 1: Create and Assign an Asset

1. **Login as ADMIN**
   ```
   POST /api/auth/login
   Body: {"username": "admin", "password": "admin123"}
   ```

2. **Authorize with token**

3. **Create an employee**
   ```
   POST /api/employees
   Body: {
     "firstName": "John",
     "lastName": "Doe",
     "email": "john.doe@company.com",
     "department": "Engineering",
     "designation": "Software Engineer",
     "joiningDate": "2024-01-15",
     "status": "ACTIVE"
   }
   ```

4. **Create an asset**
   ```
   POST /api/assets
   Body: {
     "assetTag": "LAP-001",
     "name": "MacBook Pro 16",
     "category": "LAPTOP",
     "brand": "Apple",
     "model": "MacBook Pro M3",
     "serialNumber": "C02XYZ123",
     "purchaseDate": "2024-01-10",
     "purchasePrice": 2499.99,
     "status": "AVAILABLE"
   }
   ```

5. **Assign asset to employee**
   ```
   POST /api/assignments
   Body: {
     "employeeId": 1,
     "assetId": 1,
     "notes": "Assigned for development work"
   }
   ```

### Workflow 2: View Data as Regular User

1. **Login as USER**
   ```
   POST /api/auth/login
   Body: {"username": "user", "password": "user123"}
   ```

2. **Authorize with token**

3. **View all employees**
   ```
   GET /api/employees
   ```

4. **View all assets**
   ```
   GET /api/assets
   ```

5. **View all assignments**
   ```
   GET /api/assignments
   ```

---

## Troubleshooting

### "401 Unauthorized" Error

**Problem**: You're not authenticated or token is invalid/expired.

**Solution**:
1. Login again to get a fresh token
2. Click "Authorize" and enter: `Bearer <new-token>`
3. Make sure you included "Bearer " before the token

### "403 Forbidden" Error

**Problem**: You're authenticated but don't have permission (USER trying ADMIN operation).

**Solution**:
1. Check if the endpoint requires ADMIN role
2. Login with admin credentials if you need full access
3. Re-authorize with the admin token

### Token Expired

**Problem**: JWT tokens expire after 24 hours.

**Solution**:
1. Login again to get a new token
2. Authorize with the new token

### Can't See "Authorize" Button

**Problem**: Swagger UI not loading properly or backend not running.

**Solution**:
1. Verify backend is running on port 8080
2. Refresh the page
3. Clear browser cache
4. Check browser console for errors

---

## Features in Swagger UI

### 🔐 Security

- JWT Bearer token authentication
- Role-based access control documentation
- Security requirements clearly marked

### 📝 Documentation

- Comprehensive endpoint descriptions
- Request/response examples
- Error code documentation
- Access control information

### 🧪 Testing

- Try out any endpoint directly
- Pre-filled example requests
- Real-time response viewing
- Multiple authentication contexts

### 📊 Organization

- Grouped by functionality
- Numbered sections for easy navigation
- Clear role requirements
- Detailed parameter descriptions

---

## Tips

1. **Keep Token Handy**: Copy your JWT token to a text file for easy access
2. **Test Both Roles**: Try the same operation with both ADMIN and USER to see the difference
3. **Use Examples**: Swagger provides example requests - use them as templates
4. **Check Descriptions**: Each endpoint has detailed descriptions explaining access control
5. **Monitor Responses**: Pay attention to response codes to understand what's happening

---

## Quick Reference

**Default Credentials:**
- Admin: `admin` / `admin123` (Full access)
- User: `user` / `user123` (Read-only)

**Swagger UI URL:**
- http://localhost:8080/swagger-ui.html

**Authorization Format:**
- `Bearer <your-jwt-token>`

**Token Validity:**
- 24 hours

**Access Control:**
- GET operations: All authenticated users
- POST/PUT/DELETE: ADMIN only
