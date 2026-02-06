# Service Setup Summary

## Your Current Configuration

You are running the **Ai Nexus Asset Management System** in **Local Development Mode**.

### Active Services

✅ **PostgreSQL Database**
- Running on: `localhost:5433`
- Method: Docker container
- Database: `assetdb`
- Username: `assetuser`
- Password: `assetpass`

✅ **Backend (Spring Boot)**
- Running on: `localhost:8080`
- Method: Maven (`mvn spring-boot:run`)
- Started with: `SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5433/assetdb`

✅ **Frontend (React)**
- Running on: `localhost:3000`
- Method: npm (`npm start`)

---

## How to Stop and Restart Services

### Quick Method (Using Script)

```bash
# Check status
./manage-services.sh status

# Stop all services
./manage-services.sh stop

# Start PostgreSQL
./manage-services.sh start-postgres

# Then manually start backend and frontend in separate terminals
```

### Manual Method

#### Stop Services:
1. **Backend**: Press `Ctrl+C` in the terminal running Maven
2. **Frontend**: Press `Ctrl+C` in the terminal running npm
3. **PostgreSQL**: `docker compose stop postgres`

#### Restart Services:

**Terminal 1 - Backend**:
```bash
cd backend
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5433/assetdb mvn spring-boot:run
```

**Terminal 2 - Frontend**:
```bash
cd frontend
npm start
```

**PostgreSQL** (if stopped):
```bash
docker compose up postgres -d
```

---

## Important Notes

### You Are NOT Using Docker for Backend/Frontend

Your current setup:
- ❌ Backend is NOT in a Docker container
- ❌ Frontend is NOT in a Docker container
- ✅ PostgreSQL IS in a Docker container

This means:
- **DO NOT** use `docker compose up` to start backend/frontend
- **DO NOT** use `docker compose down` to stop backend/frontend
- **DO** use `docker compose` commands ONLY for PostgreSQL

### Why This Setup?

Local development mode offers:
- ✅ Faster code iteration (no rebuild needed)
- ✅ Easier debugging
- ✅ Hot reload for frontend
- ✅ Direct access to logs
- ✅ Better IDE integration

---

## Alternative: Full Docker Mode

If you want to run everything in Docker:

### Switch to Docker Mode

1. **Stop local services**:
   ```bash
   ./manage-services.sh stop
   ```

2. **Start all services in Docker**:
   ```bash
   docker compose up -d
   ```

3. **Access the application**:
   - Frontend: http://localhost:3000
   - Backend: http://localhost:8080

### Switch Back to Local Mode

1. **Stop Docker services**:
   ```bash
   docker compose down
   ```

2. **Start local services** (see "Restart Services" above)

---

## Quick Reference

### Check What's Running
```bash
./manage-services.sh status
```

### Stop Everything
```bash
# Stop backend & frontend (Ctrl+C in terminals)
# Stop PostgreSQL
docker compose stop postgres
```

### Restart Backend Only
```bash
# Stop: Ctrl+C in backend terminal
# Start:
cd backend
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5433/assetdb mvn spring-boot:run
```

### Restart Frontend Only
```bash
# Stop: Ctrl+C in frontend terminal
# Start:
cd frontend
npm start
```

### View Logs
- **Backend**: Visible in the terminal running Maven
- **Frontend**: Visible in the terminal running npm
- **PostgreSQL**: `docker compose logs postgres`

---

## Access Points

Once all services are running:

- **Application**: http://localhost:3000
- **Backend API**: http://localhost:8080
- **Swagger UI**: http://localhost:8080/swagger-ui.html

**Login Credentials**:
- Admin: `admin` / `admin123` (full access)
- User: `user` / `user123` (read-only)

---

## Troubleshooting

### "Port already in use" Error

```bash
# Find what's using the port
lsof -i :8080  # Backend
lsof -i :3000  # Frontend
lsof -i :5433  # PostgreSQL

# Kill the process
kill -9 <PID>
```

### Backend Can't Connect to Database

1. Check PostgreSQL is running:
   ```bash
   docker compose ps postgres
   ```

2. Verify connection details:
   - Host: `localhost`
   - Port: `5433`
   - Database: `assetdb`

3. Start backend with correct URL:
   ```bash
   SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5433/assetdb mvn spring-boot:run
   ```

### Services Won't Start

1. Check for port conflicts:
   ```bash
   ./manage-services.sh status
   ```

2. Stop conflicting processes:
   ```bash
   ./manage-services.sh stop
   ```

3. Start services one by one to identify issues

---

## Documentation

For more detailed information:

- **[QUICK_REFERENCE.md](QUICK_REFERENCE.md)** - Quick commands and tips
- **[SERVICE_MANAGEMENT_GUIDE.md](SERVICE_MANAGEMENT_GUIDE.md)** - Complete service management guide
- **[README.md](README.md)** - Full project documentation
- **[AUTHENTICATION_IMPLEMENTATION.md](AUTHENTICATION_IMPLEMENTATION.md)** - Auth system details
- **[ROLE_PERMISSIONS_GUIDE.md](ROLE_PERMISSIONS_GUIDE.md)** - RBAC documentation

---

## Summary

**Your Setup**: Local Development Mode  
**To Stop**: Press `Ctrl+C` in backend and frontend terminals  
**To Restart**: Run Maven and npm commands in separate terminals  
**PostgreSQL**: Managed via Docker Compose  
**No Docker commands needed** for backend/frontend!

Use `./manage-services.sh status` anytime to check what's running.
