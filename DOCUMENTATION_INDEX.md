# Documentation Index

Welcome to the Ai Nexus Asset Management System documentation! This index will help you find the right document for your needs.

---

## 🚀 Getting Started

**New to the project? Start here:**

1. **[SERVICE_SETUP_SUMMARY.md](SERVICE_SETUP_SUMMARY.md)** ⭐ START HERE
   - Understand your current setup
   - Learn how to stop and restart services
   - Quick troubleshooting tips

2. **[QUICK_REFERENCE.md](QUICK_REFERENCE.md)** ⭐ KEEP THIS HANDY
   - Common commands
   - Default credentials
   - Quick fixes for common issues

3. **[QUICK_START_WITH_AUTH.md](QUICK_START_WITH_AUTH.md)**
   - Step-by-step guide to get started
   - How to login and use the system
   - Understanding user roles

---

## 📚 Core Documentation

### System Overview

- **[README.md](README.md)**
  - Complete project documentation
  - Features, technology stack, API endpoints
  - Installation and setup instructions

- **[SYSTEM_OVERVIEW.md](SYSTEM_OVERVIEW.md)**
  - Comprehensive system documentation
  - Module descriptions
  - Architecture and design decisions

- **[ARCHITECTURE_DIAGRAM.md](ARCHITECTURE_DIAGRAM.md)**
  - Visual architecture diagrams
  - Data flow illustrations
  - Technology stack breakdown

- **[SWAGGER_UI_GUIDE.md](SWAGGER_UI_GUIDE.md)** ⭐ NEW
  - Complete Swagger UI usage guide
  - JWT authentication in Swagger
  - Testing with different roles
  - Step-by-step workflows

---

## 🔧 Service Management

- **[SERVICE_MANAGEMENT_GUIDE.md](SERVICE_MANAGEMENT_GUIDE.md)**
  - Detailed service management instructions
  - Local vs Docker deployment modes
  - Switching between modes
  - Advanced troubleshooting

- **[manage-services.sh](manage-services.sh)**
  - Executable script for service management
  - Usage: `./manage-services.sh status`
  - Commands: start, stop, restart, status

---

## 🔐 Authentication & Security

- **[AUTHENTICATION_IMPLEMENTATION.md](AUTHENTICATION_IMPLEMENTATION.md)**
  - Technical implementation details
  - JWT token system
  - Security architecture
  - Code examples

- **[ROLE_PERMISSIONS_GUIDE.md](ROLE_PERMISSIONS_GUIDE.md)**
  - Role-based access control (RBAC)
  - ADMIN vs USER permissions
  - Access control matrix
  - UI behavior by role

---

## 📋 Specification Documents

Located in `.kiro/specs/asset-management/`:

- **[requirements.md](.kiro/specs/asset-management/requirements.md)**
  - User stories and acceptance criteria
  - Module 1: Authentication & Authorization
  - Module 2: Asset Management
  - System integration requirements

- **[design.md](.kiro/specs/asset-management/design.md)**
  - System architecture
  - Database schema
  - API design
  - UI/UX design system

- **[tasks.md](.kiro/specs/asset-management/tasks.md)**
  - Implementation task list
  - Task phases and priorities
  - Completion status
  - Implementation summary

---

## 🧪 Testing & Verification

- **[FINAL_SYSTEM_VERIFICATION.md](FINAL_SYSTEM_VERIFICATION.md)**
  - Complete system verification report
  - Test results (backend and frontend)
  - Known issues and recommendations

- **[INTEGRATION_TEST_RESULTS.md](INTEGRATION_TEST_RESULTS.md)**
  - Integration test results
  - API endpoint testing
  - Performance metrics

- **[TASK_15_VERIFICATION.md](TASK_15_VERIFICATION.md)**
  - Property-based testing verification
  - Test coverage details

---

## 🐳 Deployment

- **[docker-compose.yml](docker-compose.yml)**
  - Docker Compose configuration
  - Service definitions
  - Network and volume setup

- **[DOCKER_DEPLOYMENT_VERIFICATION.md](DOCKER_DEPLOYMENT_VERIFICATION.md)**
  - Docker deployment verification
  - Container health checks
  - Deployment troubleshooting

- **[ENVIRONMENT_VARIABLES.md](ENVIRONMENT_VARIABLES.md)**
  - Environment variable reference
  - Configuration options
  - Security considerations

---

## 📖 How to Use This Documentation

### Scenario 1: First Time Setup
1. Read [SERVICE_SETUP_SUMMARY.md](SERVICE_SETUP_SUMMARY.md)
2. Follow [QUICK_START_WITH_AUTH.md](QUICK_START_WITH_AUTH.md)
3. Keep [QUICK_REFERENCE.md](QUICK_REFERENCE.md) open

### Scenario 2: Daily Development
1. Use [QUICK_REFERENCE.md](QUICK_REFERENCE.md) for commands
2. Run `./manage-services.sh status` to check services
3. Refer to [README.md](README.md) for API endpoints
4. Use [SWAGGER_UI_GUIDE.md](SWAGGER_UI_GUIDE.md) for API testing

### Scenario 3: Understanding the System
1. Read [SYSTEM_OVERVIEW.md](SYSTEM_OVERVIEW.md)
2. Review [ARCHITECTURE_DIAGRAM.md](ARCHITECTURE_DIAGRAM.md)
3. Check [requirements.md](.kiro/specs/asset-management/requirements.md) and [design.md](.kiro/specs/asset-management/design.md)

### Scenario 4: Working with Authentication
1. Read [AUTHENTICATION_IMPLEMENTATION.md](AUTHENTICATION_IMPLEMENTATION.md)
2. Review [ROLE_PERMISSIONS_GUIDE.md](ROLE_PERMISSIONS_GUIDE.md)
3. Check [QUICK_START_WITH_AUTH.md](QUICK_START_WITH_AUTH.md) for usage

### Scenario 5: Service Management Issues
1. Check [QUICK_REFERENCE.md](QUICK_REFERENCE.md) for quick fixes
2. Read [SERVICE_MANAGEMENT_GUIDE.md](SERVICE_MANAGEMENT_GUIDE.md) for details
3. Use `./manage-services.sh` script

### Scenario 6: Deployment
1. Review [docker-compose.yml](docker-compose.yml)
2. Check [ENVIRONMENT_VARIABLES.md](ENVIRONMENT_VARIABLES.md)
3. Follow [SERVICE_MANAGEMENT_GUIDE.md](SERVICE_MANAGEMENT_GUIDE.md) for Docker mode

---

## 🎯 Quick Links by Role

### For Developers
- [README.md](README.md) - API endpoints and examples
- [SWAGGER_UI_GUIDE.md](SWAGGER_UI_GUIDE.md) - API testing with Swagger
- [ARCHITECTURE_DIAGRAM.md](ARCHITECTURE_DIAGRAM.md) - System architecture
- [AUTHENTICATION_IMPLEMENTATION.md](AUTHENTICATION_IMPLEMENTATION.md) - Auth system
- [design.md](.kiro/specs/asset-management/design.md) - Technical design

### For DevOps/System Admins
- [SERVICE_MANAGEMENT_GUIDE.md](SERVICE_MANAGEMENT_GUIDE.md) - Service management
- [docker-compose.yml](docker-compose.yml) - Docker configuration
- [ENVIRONMENT_VARIABLES.md](ENVIRONMENT_VARIABLES.md) - Configuration
- [DOCKER_DEPLOYMENT_VERIFICATION.md](DOCKER_DEPLOYMENT_VERIFICATION.md) - Deployment

### For Project Managers
- [SYSTEM_OVERVIEW.md](SYSTEM_OVERVIEW.md) - System overview
- [requirements.md](.kiro/specs/asset-management/requirements.md) - Requirements
- [tasks.md](.kiro/specs/asset-management/tasks.md) - Task list
- [FINAL_SYSTEM_VERIFICATION.md](FINAL_SYSTEM_VERIFICATION.md) - Verification

### For End Users
- [QUICK_START_WITH_AUTH.md](QUICK_START_WITH_AUTH.md) - Getting started
- [ROLE_PERMISSIONS_GUIDE.md](ROLE_PERMISSIONS_GUIDE.md) - User roles
- [QUICK_REFERENCE.md](QUICK_REFERENCE.md) - Login credentials

---

## 📝 Document Categories

### Essential (Read First)
- ⭐ [SERVICE_SETUP_SUMMARY.md](SERVICE_SETUP_SUMMARY.md)
- ⭐ [QUICK_REFERENCE.md](QUICK_REFERENCE.md)
- ⭐ [README.md](README.md)

### System Understanding
- [SYSTEM_OVERVIEW.md](SYSTEM_OVERVIEW.md)
- [ARCHITECTURE_DIAGRAM.md](ARCHITECTURE_DIAGRAM.md)
- [requirements.md](.kiro/specs/asset-management/requirements.md)
- [design.md](.kiro/specs/asset-management/design.md)

### Operations
- [SERVICE_MANAGEMENT_GUIDE.md](SERVICE_MANAGEMENT_GUIDE.md)
- [ENVIRONMENT_VARIABLES.md](ENVIRONMENT_VARIABLES.md)
- [docker-compose.yml](docker-compose.yml)

### Security
- [AUTHENTICATION_IMPLEMENTATION.md](AUTHENTICATION_IMPLEMENTATION.md)
- [ROLE_PERMISSIONS_GUIDE.md](ROLE_PERMISSIONS_GUIDE.md)

### Testing
- [FINAL_SYSTEM_VERIFICATION.md](FINAL_SYSTEM_VERIFICATION.md)
- [INTEGRATION_TEST_RESULTS.md](INTEGRATION_TEST_RESULTS.md)
- [TASK_15_VERIFICATION.md](TASK_15_VERIFICATION.md)

---

## 🔍 Search by Topic

### Authentication
- [AUTHENTICATION_IMPLEMENTATION.md](AUTHENTICATION_IMPLEMENTATION.md)
- [ROLE_PERMISSIONS_GUIDE.md](ROLE_PERMISSIONS_GUIDE.md)
- [QUICK_START_WITH_AUTH.md](QUICK_START_WITH_AUTH.md)

### Service Management
- [SERVICE_SETUP_SUMMARY.md](SERVICE_SETUP_SUMMARY.md)
- [SERVICE_MANAGEMENT_GUIDE.md](SERVICE_MANAGEMENT_GUIDE.md)
- [QUICK_REFERENCE.md](QUICK_REFERENCE.md)

### API Documentation
- [README.md](README.md) - API endpoints
- [SWAGGER_UI_GUIDE.md](SWAGGER_UI_GUIDE.md) - Swagger UI usage
- [design.md](.kiro/specs/asset-management/design.md) - API design

### Database
- [design.md](.kiro/specs/asset-management/design.md) - Schema
- [ENVIRONMENT_VARIABLES.md](ENVIRONMENT_VARIABLES.md) - Connection

### Docker
- [docker-compose.yml](docker-compose.yml)
- [SERVICE_MANAGEMENT_GUIDE.md](SERVICE_MANAGEMENT_GUIDE.md)
- [DOCKER_DEPLOYMENT_VERIFICATION.md](DOCKER_DEPLOYMENT_VERIFICATION.md)

### Testing
- [FINAL_SYSTEM_VERIFICATION.md](FINAL_SYSTEM_VERIFICATION.md)
- [INTEGRATION_TEST_RESULTS.md](INTEGRATION_TEST_RESULTS.md)

---

## 💡 Tips

1. **Bookmark** [QUICK_REFERENCE.md](QUICK_REFERENCE.md) - you'll use it often
2. **Run** `./manage-services.sh status` to check what's running
3. **Check** [SERVICE_SETUP_SUMMARY.md](SERVICE_SETUP_SUMMARY.md) if confused about your setup
4. **Use** the search function in your editor to find specific topics
5. **Keep** [QUICK_REFERENCE.md](QUICK_REFERENCE.md) open while developing

---

## 📞 Need Help?

1. Check [QUICK_REFERENCE.md](QUICK_REFERENCE.md) for quick fixes
2. Read [SERVICE_MANAGEMENT_GUIDE.md](SERVICE_MANAGEMENT_GUIDE.md) for detailed help
3. Review [README.md](README.md) troubleshooting section
4. Open an issue in the repository

---

## 📅 Last Updated

This documentation index was last updated: February 6, 2026

For the most current information, always refer to the individual documents.
