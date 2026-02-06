# Service Management Guide

## Current Setup Overview

Your Ai Nexus Asset Management System can run in **two different modes**:

### Mode 1: Local Development (Currently Active)
- **PostgreSQL**: Running locally on port 5433
- **Backend**: Running via Maven on port 8080
- **Frontend**: Running via npm on port 3000

### Mode 2: Docker Deployment (Available but not active)
- All services run in Docker containers
- Managed via `docker-compose.yml`

---

## 🚀 Local Development Mode (Current Setup)

### Starting Services

#### 1. Start PostgreSQL
If PostgreSQL is installed locally:
```bash
# Check if PostgreSQL is running
pg_isready -p 5433

# If not running, start it (macOS with Homebrew)
brew services start postgresql@15

# Or start manually
pg_ctl -D /usr/local/var/postgresql@15 start
```

If using Docker for PostgreSQL only:
```bash
docker compose up postgres -d
```

#### 2. Start Backend
```bash
cd backend

# Start with correct database URL (port 5433)
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5433/assetdb mvn spring-boot:run
```

**Backend will be available at**: http://localhost:8080

#### 3. Start Frontend
Open a new terminal:
```bash
cd frontend

# Install dependencies (first time only)
npm install

# Start development server
npm start
```

**Frontend will be available at**: http://localhost:3000

---

### Stopping Services

#### Stop Backend
- Press `Ctrl+C` in the terminal running Maven
- Or find and kill the process:
```bash
# Find the backend process
lsof -i :8080

# Kill it (replace PID with actual process ID)
kill -9 <PID>
```

#### Stop Frontend
- Press `Ctrl+C` in the terminal running npm
- Or find and kill the process:
```bash
# Find the frontend process
lsof -i :3000

# Kill it (replace PID with actual process ID)
kill -9 <PID>
```

#### Stop PostgreSQL
If running locally:
```bash
# macOS with Homebrew
brew services stop postgresql@15

# Or manually
pg_ctl -D /usr/local/var/postgresql@15 stop
```

If using Docker:
```bash
docker compose stop postgres
```

---

### Restarting Services

#### Quick Restart (Keep Database Running)
1. Stop backend: `Ctrl+C` in backend terminal
2. Stop frontend: `Ctrl+C` in frontend terminal
3. Start backend again: `cd backend && SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5433/assetdb mvn spring-boot:run`
4. Start frontend again: `cd frontend && npm start`

#### Full Restart (Including Database)
1. Stop all services (see "Stopping Services" above)
2. Start PostgreSQL first
3. Start backend
4. Start frontend

---

### Checking Service Status

```bash
# Check if PostgreSQL is running on port 5433
lsof -i :5433

# Check if backend is running on port 8080
lsof -i :8080

# Check if frontend is running on port 3000
lsof -i :3000

# Or check all at once
lsof -i :5433 -i :8080 -i :3000
```

---

## 🐳 Docker Deployment Mode

### Starting All Services with Docker

```bash
# Start all services (PostgreSQL, Backend, Frontend)
docker compose up -d

# View logs
docker compose logs -f

# View logs for specific service
docker compose logs -f backend
docker compose logs -f frontend
docker compose logs -f postgres
```

**Access points**:
- Frontend: http://localhost:3000
- Backend: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html

### Stopping Docker Services

```bash
# Stop all services (keeps data)
docker compose stop

# Stop and remove containers (keeps data)
docker compose down

# Stop and remove everything including data
docker compose down -v
```

### Restarting Docker Services

```bash
# Restart all services
docker compose restart

# Restart specific service
docker compose restart backend
docker compose restart frontend
docker compose restart postgres

# Rebuild and restart (after code changes)
docker compose up -d --build
```

### Checking Docker Service Status

```bash
# List running containers
docker compose ps

# Check service health
docker compose ps postgres

# View resource usage
docker stats
```

---

## 🔄 Switching Between Modes

### From Local to Docker

1. **Stop all local services**:
   ```bash
   # Stop backend (Ctrl+C)
   # Stop frontend (Ctrl+C)
   # Stop local PostgreSQL
   brew services stop postgresql@15
   ```

2. **Start Docker services**:
   ```bash
   docker compose up -d
   ```

3. **Note**: Docker uses port 5433 for PostgreSQL (mapped from container's 5432)

### From Docker to Local

1. **Stop Docker services**:
   ```bash
   docker compose down
   ```

2. **Start local services** (see "Local Development Mode" above)

---

## 🛠️ Common Tasks

### View Backend Logs (Local)
Backend logs appear in the terminal where you ran `mvn spring-boot:run`

### View Frontend Logs (Local)
Frontend logs appear in the terminal where you ran `npm start`

### Access Database (Local)
```bash
# Connect to PostgreSQL
psql -h localhost -p 5433 -U assetuser -d assetdb

# Password: assetpass
```

### Access Database (Docker)
```bash
# Connect to PostgreSQL in Docker
docker compose exec postgres psql -U assetuser -d assetdb
```

### Clear Database and Restart Fresh

**Local Mode**:
```bash
# Drop and recreate database
psql -h localhost -p 5433 -U assetuser -d postgres -c "DROP DATABASE IF EXISTS assetdb;"
psql -h localhost -p 5433 -U assetuser -d postgres -c "CREATE DATABASE assetdb;"

# Restart backend (it will recreate tables)
cd backend
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5433/assetdb mvn spring-boot:run
```

**Docker Mode**:
```bash
# Remove volume and restart
docker compose down -v
docker compose up -d
```

### Update Code and Restart

**Local Mode**:
1. Make code changes
2. Stop backend/frontend (`Ctrl+C`)
3. Restart services

**Docker Mode**:
```bash
# Rebuild and restart
docker compose up -d --build
```

---

## 📋 Quick Reference Commands

### Local Development
```bash
# Start everything
cd backend && SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5433/assetdb mvn spring-boot:run &
cd frontend && npm start &

# Stop everything
# Press Ctrl+C in each terminal
```

### Docker Deployment
```bash
# Start everything
docker compose up -d

# Stop everything
docker compose down

# Restart everything
docker compose restart

# View logs
docker compose logs -f
```

---

## 🔍 Troubleshooting

### "Port already in use" Error

**Backend (port 8080)**:
```bash
lsof -i :8080
kill -9 <PID>
```

**Frontend (port 3000)**:
```bash
lsof -i :3000
kill -9 <PID>
```

**PostgreSQL (port 5433)**:
```bash
lsof -i :5433
kill -9 <PID>
```

### Backend Can't Connect to Database

**Check PostgreSQL is running**:
```bash
pg_isready -p 5433
```

**Verify connection details**:
- Host: localhost
- Port: 5433
- Database: assetdb
- Username: assetuser
- Password: assetpass

**Start backend with correct URL**:
```bash
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5433/assetdb mvn spring-boot:run
```

### Frontend Can't Connect to Backend

1. Verify backend is running: http://localhost:8080/api/employees
2. Check CORS configuration in backend
3. Clear browser cache and reload

### Docker Services Won't Start

```bash
# Check Docker is running
docker ps

# Check for port conflicts
lsof -i :3000 -i :8080 -i :5433

# View detailed logs
docker compose logs

# Remove old containers and try again
docker compose down -v
docker compose up -d
```

---

## 💡 Recommendations

### For Development
- **Use Local Mode**: Faster iteration, easier debugging
- Keep PostgreSQL running in Docker: `docker compose up postgres -d`
- Run backend and frontend locally

### For Testing/Demo
- **Use Docker Mode**: Consistent environment, easy to share
- Single command to start everything
- No local dependencies needed

### For Production
- Use Docker with proper environment variables
- Set up proper secrets management
- Configure reverse proxy (nginx)
- Enable HTTPS

---

## 📞 Default Credentials

**Admin User**:
- Username: `admin`
- Password: `admin123`
- Role: ADMIN (full access)

**Regular User**:
- Username: `user`
- Password: `user123`
- Role: USER (read-only access)

---

## 🎯 Your Current Setup Summary

Based on your current configuration:

✅ **PostgreSQL**: Running locally on port 5433  
✅ **Backend**: Started with `SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5433/assetdb mvn spring-boot:run`  
✅ **Frontend**: Started with `npm start`  

**To stop and restart everything**:
1. Press `Ctrl+C` in backend terminal
2. Press `Ctrl+C` in frontend terminal
3. Restart backend: `cd backend && SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5433/assetdb mvn spring-boot:run`
4. Restart frontend: `cd frontend && npm start`

**No Docker commands needed** for your current setup!
