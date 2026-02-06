# Quick Start Guide - AI-Nexus Asset Management System

## 🚀 Getting Started with Authentication

### Prerequisites
- Java 17+
- Node.js 16+
- PostgreSQL 15+
- Maven
- Docker (optional)

## Option 1: Run with Docker (Recommended)

```bash
# Build and start all services
docker-compose up --build

# Access the application
Frontend: http://localhost:3000
Backend API: http://localhost:8080
Swagger UI: http://localhost:8080/swagger-ui.html
```

## Option 2: Run Locally

### 1. Start PostgreSQL
```bash
# Using Docker
docker run --name asset-postgres \
  -e POSTGRES_DB=assetdb \
  -e POSTGRES_USER=assetuser \
  -e POSTGRES_PASSWORD=assetpass \
  -p 5432:5432 \
  -d postgres:15-alpine
```

### 2. Start Backend
```bash
cd backend
mvn clean install
mvn spring-boot:run
```

Backend will start on http://localhost:8080

### 3. Start Frontend
```bash
cd frontend
npm install
npm start
```

Frontend will start on http://localhost:3000

## 🔐 Login Credentials

### Admin Account (Full Access)
- **Username:** `admin`
- **Password:** `admin123`
- **Permissions:** Create, Read, Update, Delete all resources

### User Account (Read-Only)
- **Username:** `user`
- **Password:** `user123`
- **Permissions:** View all resources only

## 📱 Using the Application

### 1. Login
1. Navigate to http://localhost:3000
2. You'll be redirected to the login page
3. Enter credentials (admin/admin123 or user/user123)
4. Click "Sign In"

### 2. Dashboard
- View system metrics
- See total employees, assets, and assignments
- Monitor available vs assigned assets

### 3. Employee Management
- **View:** All users can view employees
- **Create/Edit/Delete:** Admin only
- Filter by status and department

### 4. Asset Management
- **View:** All users can view assets
- **Create/Edit/Delete:** Admin only
- Filter by status and category

### 5. Assignment Management
- **View:** All users can view assignments
- **Assign/Return:** Admin only
- Track asset assignments and returns

### 6. Logout
- Click the "Logout" button in the navigation bar
- You'll be redirected to the login page

## 🎯 Key Features

### Authentication & Authorization
✅ JWT-based authentication
✅ Role-based access control (ADMIN/USER)
✅ Secure password hashing
✅ Token expiration (24 hours)
✅ Automatic token refresh on API calls

### Dashboard
✅ "AI-Nexus Asset Management System" branding
✅ Real-time metrics
✅ Professional UI with gradient styling

### Security
✅ Protected API endpoints
✅ CORS configuration
✅ Input validation
✅ SQL injection prevention

## 🔧 Configuration

### Backend Configuration
Edit `backend/src/main/resources/application.yml`:

```yaml
# Database Configuration
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/assetdb
    username: assetuser
    password: assetpass

# JWT Configuration (optional - has defaults)
jwt:
  secret: your-secret-key-change-in-production
  expiration: 86400000  # 24 hours
```

### Frontend Configuration
Edit `frontend/src/services/api.js`:

```javascript
const API_BASE_URL = 'http://localhost:8080/api';
```

## 📊 Testing the System

### Test Admin Access
1. Login as admin (admin/admin123)
2. Create a new employee
3. Create a new asset
4. Assign asset to employee
5. Return asset
6. All operations should succeed

### Test User Access
1. Login as user (user/user123)
2. View employees, assets, and assignments
3. Try to create a new employee
4. Should see error: "Access Denied" or 403 Forbidden
5. Only viewing should work

## 🐛 Troubleshooting

### Backend won't start
- Check PostgreSQL is running
- Verify database credentials
- Check port 8080 is not in use

### Frontend won't start
- Run `npm install` first
- Check port 3000 is not in use
- Clear npm cache: `npm cache clean --force`

### Login fails
- Check backend is running
- Verify credentials (admin/admin123)
- Check browser console for errors
- Check backend logs

### 401 Unauthorized errors
- Token may have expired (24 hours)
- Logout and login again
- Check browser localStorage for token

### CORS errors
- Verify backend CORS configuration
- Check frontend is running on http://localhost:3000
- Clear browser cache

## 📚 API Documentation

Access Swagger UI at: http://localhost:8080/swagger-ui.html

### Authentication Endpoints
- `POST /api/auth/login` - Login
- `POST /api/auth/logout` - Logout

### Employee Endpoints
- `GET /api/employees` - List all employees
- `GET /api/employees/{id}` - Get employee by ID
- `POST /api/employees` - Create employee (Admin only)
- `PUT /api/employees/{id}` - Update employee (Admin only)
- `DELETE /api/employees/{id}` - Delete employee (Admin only)

### Asset Endpoints
- `GET /api/assets` - List all assets
- `GET /api/assets/{id}` - Get asset by ID
- `POST /api/assets` - Create asset (Admin only)
- `PUT /api/assets/{id}` - Update asset (Admin only)
- `DELETE /api/assets/{id}` - Delete asset (Admin only)

### Assignment Endpoints
- `GET /api/assignments` - List all assignments
- `POST /api/assignments` - Create assignment (Admin only)
- `PUT /api/assignments/{id}/return` - Return asset (Admin only)
- `GET /api/assignments/employee/{id}` - Get employee assignments

## 🔒 Security Best Practices

### For Development
✅ Use provided default credentials
✅ Test with both admin and user roles
✅ Keep backend and frontend on localhost

### For Production
⚠️ Change JWT secret key
⚠️ Use strong passwords
⚠️ Enable HTTPS
⚠️ Update CORS origins
⚠️ Set up proper database credentials
⚠️ Implement rate limiting
⚠️ Add audit logging

## 📞 Support

For issues or questions:
1. Check the troubleshooting section above
2. Review `AUTHENTICATION_IMPLEMENTATION.md` for detailed documentation
3. Check backend logs for errors
4. Check browser console for frontend errors

## 🎉 You're All Set!

The AI-Nexus Asset Management System is now running with full authentication and authorization. Enjoy managing your assets securely!

---

**Default Credentials Reminder:**
- Admin: admin / admin123
- User: user / user123

**Important URLs:**
- Frontend: http://localhost:3000
- Backend: http://localhost:8080
- Swagger: http://localhost:8080/swagger-ui.html
