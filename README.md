# Asset Management System

A full-stack web application for managing company assets, employees, and asset assignments with role-based access control. Built with Spring Boot (Java), React, and PostgreSQL.

> **� Documentation Index:** See [DOCUMENTATION_INDEX.md](DOCUMENTATION_INDEX.md) for a complete guide to all documentation.

> **�📌 New to this project?** Check [SERVICE_SETUP_SUMMARY.md](SERVICE_SETUP_SUMMARY.md) to understand your current setup and how to manage services.

> **🚀 Quick Start:** See [QUICK_REFERENCE.md](QUICK_REFERENCE.md) for common commands and credentials.

## Features

### Module 1: Authentication & Authorization
- **JWT-based Authentication**: Secure token-based authentication system
- **Role-Based Access Control (RBAC)**: Two roles - ADMIN (full access) and USER (read-only)
- **Protected Routes**: Frontend routes protected based on authentication status
- **Secure Password Storage**: BCrypt password hashing
- **Session Management**: Token-based session with automatic logout

### Module 2: Asset Management
- **Employee Management**: Create, update, view, and soft-delete employee records
- **Asset Management**: Track company assets including laptops, monitors, phones, and other equipment
- **Asset Assignment**: Assign assets to employees and track assignment history
- **Dashboard**: Real-time metrics showing total employees, assets, assigned and available assets
- **Search & Filter**: Filter employees by department/status and assets by category/status
- **RESTful API**: Well-documented API with Swagger/OpenAPI support

## Technology Stack

### Backend
- Java 17
- Spring Boot 3.2.0
- Spring Data JPA with Hibernate
- PostgreSQL 15
- SpringDoc OpenAPI (Swagger)
- Maven

### Frontend
- React 18
- React Router
- Axios
- CSS3

### DevOps
- Docker & Docker Compose
- Maven for backend builds
- npm for frontend builds

## Prerequisites

- Docker and Docker Compose installed
- Java 17+ (for local development)
- Node.js 16+ and npm (for local development)
- Maven 3.6+ (for local development)

## Quick Start

You can run the application in two ways:

### Option 1: Using the Service Manager Script (Recommended)

```bash
# Check service status
./manage-services.sh status

# Start all services
./manage-services.sh start

# Stop all services
./manage-services.sh stop

# Restart all services
./manage-services.sh restart
```

### Option 2: Docker Compose (Easiest for Testing)

```bash
# Start all services (PostgreSQL, Backend, Frontend)
docker compose up -d

# Wait for services to start (about 30-60 seconds)
# Check logs if needed
docker compose logs -f backend

# Stop the application
docker compose down

# Stop and remove all data
docker compose down -v
```

### Option 3: Manual Local Development

See the "Local Development Setup" section below for detailed instructions.

---

## Access Points

Once services are running:
- **Frontend**: http://localhost:3000
- **Backend API**: http://localhost:8080
- **API Documentation (Swagger UI)**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/api-docs

**Default Login Credentials**:
- Admin: `admin` / `admin123` (full access)
- User: `user` / `user123` (read-only access)

## Local Development Setup

### Prerequisites
- Java 17+
- Node.js 16+ and npm
- Maven 3.6+
- PostgreSQL 15+ (or Docker for PostgreSQL only)

### Backend Setup

1. Start PostgreSQL database:
```bash
# Option A: Using Docker (Recommended)
docker compose up postgres -d

# Option B: Using local PostgreSQL (macOS with Homebrew)
brew services start postgresql@15
```

2. Navigate to backend directory and run:
```bash
cd backend

# If PostgreSQL is on port 5433 (Docker default in this project)
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5433/assetdb mvn spring-boot:run

# If PostgreSQL is on port 5432 (local default)
mvn spring-boot:run
```

The backend will start on http://localhost:8080

### Frontend Setup

1. Navigate to frontend directory:
```bash
cd frontend
```

2. Install dependencies (first time only):
```bash
npm install
```

3. Start the development server:
```bash
npm start
```

The frontend will start on http://localhost:3000

### Quick Service Management

Use the provided script for easy service management:

```bash
# Check what's running
./manage-services.sh status

# Stop all services
./manage-services.sh stop

# Start PostgreSQL
./manage-services.sh start-postgres

# Get commands to start backend/frontend
./manage-services.sh start
```

For detailed service management instructions, see [SERVICE_MANAGEMENT_GUIDE.md](SERVICE_MANAGEMENT_GUIDE.md).

## Environment Variables

### Backend Environment Variables

| Variable | Description | Default Value |
|----------|-------------|---------------|
| `SPRING_DATASOURCE_URL` | PostgreSQL JDBC connection URL | `jdbc:postgresql://localhost:5432/assetdb` |
| `SPRING_DATASOURCE_USERNAME` | Database username | `assetuser` |
| `SPRING_DATASOURCE_PASSWORD` | Database password | `assetpass` |

### PostgreSQL Environment Variables

| Variable | Description | Default Value |
|----------|-------------|---------------|
| `POSTGRES_DB` | Database name | `assetdb` |
| `POSTGRES_USER` | Database username | `assetuser` |
| `POSTGRES_PASSWORD` | Database password | `assetpass` |

## API Endpoints

### Authentication Endpoints

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| POST | `/api/auth/login` | Login with username/password | Public |
| POST | `/api/auth/logout` | Logout current user | Authenticated |

### Employee Endpoints

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| GET | `/api/employees` | Get all employees | Authenticated |
| GET | `/api/employees/{id}` | Get employee by ID | Authenticated |
| POST | `/api/employees` | Create new employee | ADMIN only |
| PUT | `/api/employees/{id}` | Update employee | ADMIN only |
| DELETE | `/api/employees/{id}` | Soft delete employee | ADMIN only |

### Asset Endpoints

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| GET | `/api/assets` | Get all assets | Authenticated |
| GET | `/api/assets/{id}` | Get asset by ID | Authenticated |
| POST | `/api/assets` | Create new asset | ADMIN only |
| PUT | `/api/assets/{id}` | Update asset | ADMIN only |
| DELETE | `/api/assets/{id}` | Delete asset | ADMIN only |

### Assignment Endpoints

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| GET | `/api/assignments` | Get all assignments | Authenticated |
| POST | `/api/assignments` | Create new assignment | ADMIN only |
| PUT | `/api/assignments/{id}/return` | Mark assignment as returned | ADMIN only |
| GET | `/api/assignments/employee/{id}` | Get assignments by employee | Authenticated |

## API Request Examples

### Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }'
```

Response:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "username": "admin",
  "role": "ADMIN"
}
```

### Create Employee (Requires ADMIN role)
```bash
# First, get the token from login response
TOKEN="your-jwt-token-here"

curl -X POST http://localhost:8080/api/employees \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "firstName": "John",
    "lastName": "Doe",
    "email": "john.doe@company.com",
    "department": "Engineering",
    "designation": "Software Engineer",
    "joiningDate": "2024-01-15",
    "status": "ACTIVE"
  }'
```

### Create Asset (Requires ADMIN role)
```bash
curl -X POST http://localhost:8080/api/assets \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "assetTag": "LAP-001",
    "name": "MacBook Pro 16",
    "category": "LAPTOP",
    "brand": "Apple",
    "model": "MacBook Pro M3",
    "serialNumber": "C02XYZ123",
    "purchaseDate": "2024-01-10",
    "purchasePrice": 2499.99,
    "status": "AVAILABLE"
  }'
```

### Assign Asset to Employee (Requires ADMIN role)
```bash
curl -X POST http://localhost:8080/api/assignments \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "employeeId": 1,
    "assetId": 1,
    "notes": "Assigned for development work"
  }'
```

### Get All Employees (Any authenticated user)
```bash
curl -X GET http://localhost:8080/api/employees \
  -H "Authorization: Bearer $TOKEN"
```

## Testing

### Backend Tests

Run all backend tests (unit, integration, and property-based tests):
```bash
cd backend
./mvnw test
```

Run only unit tests:
```bash
./mvnw test -Dtest="*Test"
```

Run only property-based tests:
```bash
./mvnw test -Dtest="*PropertyTest"
```

### Frontend Tests

Run frontend tests:
```bash
cd frontend
npm test
```

### Performance Testing

Run the performance test script to verify API response times and dashboard load time:
```bash
./test-performance.sh
```

This script verifies:
- API response times are < 500ms
- Dashboard loads in < 2 seconds
- Swagger UI is accessible
- All endpoints return correct HTTP status codes

### Sample Data Testing

Run the sample data script to populate the database with test data:
```bash
./test-sample-data.sh
```

This script creates:
- 25 employees
- 50 assets
- 30 asset assignments

And verifies performance requirements are met with the sample data.

## Database Schema

### Users Table
- `id` (BIGSERIAL, PRIMARY KEY)
- `username` (VARCHAR, UNIQUE)
- `password` (VARCHAR) - BCrypt hashed
- `role` (VARCHAR) - ADMIN or USER

### Employees Table
- `id` (BIGSERIAL, PRIMARY KEY)
- `first_name` (VARCHAR)
- `last_name` (VARCHAR)
- `email` (VARCHAR, UNIQUE)
- `department` (VARCHAR)
- `designation` (VARCHAR)
- `joining_date` (DATE)
- `status` (VARCHAR) - ACTIVE or INACTIVE

### Assets Table
- `id` (BIGSERIAL, PRIMARY KEY)
- `asset_tag` (VARCHAR, UNIQUE)
- `name` (VARCHAR)
- `category` (VARCHAR) - LAPTOP, MONITOR, PHONE, LICENSE, etc.
- `brand` (VARCHAR)
- `model` (VARCHAR)
- `serial_number` (VARCHAR)
- `purchase_date` (DATE)
- `purchase_price` (DECIMAL)
- `status` (VARCHAR) - AVAILABLE, ASSIGNED, MAINTENANCE, RETIRED

### Asset Assignments Table
- `id` (BIGSERIAL, PRIMARY KEY)
- `employee_id` (BIGINT, FOREIGN KEY)
- `asset_id` (BIGINT, FOREIGN KEY)
- `assigned_date` (DATE)
- `return_date` (DATE)
- `notes` (TEXT)
- `status` (VARCHAR) - ACTIVE or RETURNED

## Performance Requirements

- API response time: < 500ms for standard queries
- Dashboard load time: < 2 seconds
- Supports 1000+ employees
- Supports 5000+ assets
- Handles 10+ concurrent users

## Project Structure

```
asset-management/
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/company/asset/
│   │   │   │   ├── controller/      # REST controllers
│   │   │   │   ├── service/         # Business logic
│   │   │   │   ├── repository/      # Data access
│   │   │   │   ├── model/           # Entity classes
│   │   │   │   ├── security/        # JWT & Security config
│   │   │   │   ├── dto/             # Data transfer objects
│   │   │   │   └── config/          # Configuration
│   │   │   └── resources/
│   │   │       └── application.yml  # Application config
│   │   └── test/                    # Tests
│   ├── Dockerfile
│   └── pom.xml
├── frontend/
│   ├── src/
│   │   ├── components/              # React components
│   │   ├── context/                 # Auth context
│   │   ├── services/                # API service layer
│   │   ├── App.js
│   │   └── index.js
│   ├── Dockerfile
│   ├── nginx.conf
│   └── package.json
├── docker-compose.yml
├── manage-services.sh               # Service management script
├── SERVICE_MANAGEMENT_GUIDE.md      # Detailed service guide
├── AUTHENTICATION_IMPLEMENTATION.md # Auth system docs
├── ROLE_PERMISSIONS_GUIDE.md        # RBAC documentation
└── README.md
```

## Troubleshooting

### Service Management Issues

For detailed troubleshooting, see [SERVICE_MANAGEMENT_GUIDE.md](SERVICE_MANAGEMENT_GUIDE.md)

**Quick fixes**:

```bash
# Check what's running
./manage-services.sh status

# Stop everything and start fresh
./manage-services.sh stop
./manage-services.sh start
```

### Backend won't start
- Check if PostgreSQL is running: `./manage-services.sh status`
- Verify database connection:
  - Host: localhost
  - Port: 5433 (Docker) or 5432 (local)
  - Database: assetdb
  - Username: assetuser
  - Password: assetpass
- Check backend logs in the terminal where Maven is running

### Frontend can't connect to backend
- Ensure backend is running: http://localhost:8080/api/employees
- Check browser console for errors
- Verify JWT token is being sent with requests
- Clear browser cache and reload

### Authentication Issues
- Verify credentials: admin/admin123 or user/user123
- Check if JWT token is expired (tokens expire after 24 hours)
- Clear localStorage and login again
- Check backend logs for authentication errors

### Database connection issues
- Verify PostgreSQL is running on correct port
- Check database credentials in environment variables
- Ensure database 'assetdb' exists
- For Docker: `docker compose logs postgres`

### Port conflicts
- Check if ports are in use: `./manage-services.sh status`
- Kill processes using ports: `lsof -ti:PORT | xargs kill -9`
- Modify `docker-compose.yml` if needed

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Run tests to ensure everything works
5. Submit a pull request

## License

This project is licensed under the MIT License.

## Support

For detailed documentation:
- **Service Management**: [SERVICE_MANAGEMENT_GUIDE.md](SERVICE_MANAGEMENT_GUIDE.md)
- **Authentication System**: [AUTHENTICATION_IMPLEMENTATION.md](AUTHENTICATION_IMPLEMENTATION.md)
- **Role Permissions**: [ROLE_PERMISSIONS_GUIDE.md](ROLE_PERMISSIONS_GUIDE.md)
- **Quick Start Guide**: [QUICK_START_WITH_AUTH.md](QUICK_START_WITH_AUTH.md)
- **System Overview**: [SYSTEM_OVERVIEW.md](SYSTEM_OVERVIEW.md)

For issues and questions, please open an issue in the repository.
