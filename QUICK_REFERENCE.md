# Quick Reference Card

## 🚀 Start Services

### Local Development (Current Setup)
```bash
# Terminal 1: Start PostgreSQL
docker compose up postgres -d

# Terminal 2: Start Backend
cd backend
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5433/assetdb mvn spring-boot:run

# Terminal 3: Start Frontend
cd frontend
npm start
```

### Docker (All Services)
```bash
docker compose up -d
```

---

## 🛑 Stop Services

### Local Development
```bash
# Stop Backend & Frontend: Press Ctrl+C in each terminal

# Stop PostgreSQL
docker compose stop postgres

# Or use the script
./manage-services.sh stop
```

### Docker
```bash
docker compose down
```

---

## 🔄 Restart Services

### Local Development
```bash
# Stop services (Ctrl+C in terminals)
# Then restart with the same commands above

# Or use the script
./manage-services.sh restart
```

### Docker
```bash
docker compose restart
```

---

## 🔍 Check Status

```bash
# Using the script
./manage-services.sh status

# Manual check
lsof -i :5433  # PostgreSQL
lsof -i :8080  # Backend
lsof -i :3000  # Frontend
```

---

## 🌐 Access Points

- **Frontend**: http://localhost:3000
- **Backend API**: http://localhost:8080
- **Swagger UI**: http://localhost:8080/swagger-ui.html

---

## 🔐 Default Credentials

**Admin User** (Full Access):
- Username: `admin`
- Password: `admin123`

**Regular User** (Read-Only):
- Username: `user`
- Password: `user123`

---

## 📊 Database Connection

**Local PostgreSQL**:
```bash
psql -h localhost -p 5433 -U assetuser -d assetdb
# Password: assetpass
```

**Docker PostgreSQL**:
```bash
docker compose exec postgres psql -U assetuser -d assetdb
```

---

## 🐛 Common Issues

### Port Already in Use
```bash
# Find and kill process
lsof -ti:8080 | xargs kill -9  # Backend
lsof -ti:3000 | xargs kill -9  # Frontend
lsof -ti:5433 | xargs kill -9  # PostgreSQL
```

### Backend Can't Connect to Database
```bash
# Check PostgreSQL is running
pg_isready -p 5433

# Restart backend with correct URL
cd backend
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5433/assetdb mvn spring-boot:run
```

### Clear Database and Start Fresh
```bash
# Docker mode
docker compose down -v
docker compose up -d

# Local mode
psql -h localhost -p 5433 -U assetuser -d postgres -c "DROP DATABASE IF EXISTS assetdb;"
psql -h localhost -p 5433 -U assetuser -d postgres -c "CREATE DATABASE assetdb;"
# Then restart backend
```

---

## 📝 Useful Commands

### Backend
```bash
# Run tests
cd backend
mvn test

# Clean and rebuild
mvn clean install

# Skip tests
mvn spring-boot:run -DskipTests
```

### Frontend
```bash
# Install dependencies
cd frontend
npm install

# Run tests
npm test

# Build for production
npm run build
```

### Docker
```bash
# View logs
docker compose logs -f

# View specific service logs
docker compose logs -f backend

# Rebuild containers
docker compose up -d --build

# Remove everything
docker compose down -v
```

---

## 📚 Documentation

- [SERVICE_MANAGEMENT_GUIDE.md](SERVICE_MANAGEMENT_GUIDE.md) - Detailed service management
- [AUTHENTICATION_IMPLEMENTATION.md](AUTHENTICATION_IMPLEMENTATION.md) - Auth system details
- [ROLE_PERMISSIONS_GUIDE.md](ROLE_PERMISSIONS_GUIDE.md) - RBAC documentation
- [QUICK_START_WITH_AUTH.md](QUICK_START_WITH_AUTH.md) - Getting started guide
- [SYSTEM_OVERVIEW.md](SYSTEM_OVERVIEW.md) - Complete system documentation
- [README.md](README.md) - Full project documentation

---

## 🎯 Your Current Setup

✅ **Mode**: Local Development  
✅ **PostgreSQL**: Port 5433 (Docker)  
✅ **Backend**: Port 8080 (Maven)  
✅ **Frontend**: Port 3000 (npm)  

**No Docker commands needed** for backend/frontend!
