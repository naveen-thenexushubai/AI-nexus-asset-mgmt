# Environment Variables Documentation

This document describes all environment variables used in the Asset Management System.

## Backend Environment Variables

### Database Configuration

#### SPRING_DATASOURCE_URL
- **Description**: PostgreSQL JDBC connection URL
- **Required**: Yes
- **Default**: `jdbc:postgresql://localhost:5432/assetdb`
- **Format**: `jdbc:postgresql://<host>:<port>/<database_name>`
- **Example**: `jdbc:postgresql://postgres:5432/assetdb`
- **Usage**: Specifies the database connection endpoint

#### SPRING_DATASOURCE_USERNAME
- **Description**: Database username for authentication
- **Required**: Yes
- **Default**: `assetuser`
- **Example**: `assetuser`
- **Usage**: Username to connect to PostgreSQL database

#### SPRING_DATASOURCE_PASSWORD
- **Description**: Database password for authentication
- **Required**: Yes
- **Default**: `assetpass`
- **Example**: `mySecurePassword123`
- **Security**: Should be kept secret and not committed to version control
- **Usage**: Password to connect to PostgreSQL database

### Application Configuration

#### SERVER_PORT
- **Description**: Port on which the Spring Boot application runs
- **Required**: No
- **Default**: `8080`
- **Example**: `8080`
- **Usage**: HTTP port for the backend API

#### SPRING_JPA_HIBERNATE_DDL_AUTO
- **Description**: Hibernate DDL auto mode
- **Required**: No
- **Default**: `update`
- **Options**: `none`, `validate`, `update`, `create`, `create-drop`
- **Example**: `update`
- **Usage**: Controls database schema generation
- **Recommendation**: Use `update` for development, `validate` for production

#### SPRING_JPA_SHOW_SQL
- **Description**: Enable SQL query logging
- **Required**: No
- **Default**: `false`
- **Options**: `true`, `false`
- **Example**: `true`
- **Usage**: Logs all SQL queries to console (useful for debugging)

## PostgreSQL Environment Variables

### POSTGRES_DB
- **Description**: Name of the PostgreSQL database to create
- **Required**: Yes
- **Default**: `assetdb`
- **Example**: `assetdb`
- **Usage**: Database name used by the application

### POSTGRES_USER
- **Description**: PostgreSQL superuser username
- **Required**: Yes
- **Default**: `assetuser`
- **Example**: `assetuser`
- **Usage**: Username for database access

### POSTGRES_PASSWORD
- **Description**: PostgreSQL superuser password
- **Required**: Yes
- **Default**: `assetpass`
- **Example**: `mySecurePassword123`
- **Security**: Should be kept secret and not committed to version control
- **Usage**: Password for database access

## Frontend Environment Variables

### REACT_APP_API_BASE_URL
- **Description**: Base URL for backend API
- **Required**: No (hardcoded in api.js)
- **Default**: `http://localhost:8080`
- **Example**: `http://api.company.com`
- **Usage**: Backend API endpoint for frontend to connect to
- **Note**: Currently hardcoded in `frontend/src/services/api.js`

## Docker Compose Configuration

The `docker-compose.yml` file uses these environment variables:

```yaml
services:
  postgres:
    environment:
      POSTGRES_DB: assetdb
      POSTGRES_USER: assetuser
      POSTGRES_PASSWORD: assetpass

  backend:
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/assetdb
      SPRING_DATASOURCE_USERNAME: assetuser
      SPRING_DATASOURCE_PASSWORD: assetpass
```

## Setting Environment Variables

### For Docker Compose

Create a `.env` file in the project root:

```bash
# Database Configuration
POSTGRES_DB=assetdb
POSTGRES_USER=assetuser
POSTGRES_PASSWORD=mySecurePassword123

# Backend Configuration
SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/assetdb
SPRING_DATASOURCE_USERNAME=assetuser
SPRING_DATASOURCE_PASSWORD=mySecurePassword123
```

Then reference in `docker-compose.yml`:

```yaml
services:
  postgres:
    environment:
      POSTGRES_DB: ${POSTGRES_DB}
      POSTGRES_USER: ${POSTGRES_USER}
      POSTGRES_PASSWORD: ${POSTGRES_PASSWORD}
```

### For Local Development

#### macOS/Linux

```bash
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/assetdb
export SPRING_DATASOURCE_USERNAME=assetuser
export SPRING_DATASOURCE_PASSWORD=assetpass
```

#### Windows (Command Prompt)

```cmd
set SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/assetdb
set SPRING_DATASOURCE_USERNAME=assetuser
set SPRING_DATASOURCE_PASSWORD=assetpass
```

#### Windows (PowerShell)

```powershell
$env:SPRING_DATASOURCE_URL="jdbc:postgresql://localhost:5432/assetdb"
$env:SPRING_DATASOURCE_USERNAME="assetuser"
$env:SPRING_DATASOURCE_PASSWORD="assetpass"
```

### In application.yml

You can also set defaults in `backend/src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: ${SPRING_DATASOURCE_URL:jdbc:postgresql://localhost:5432/assetdb}
    username: ${SPRING_DATASOURCE_USERNAME:assetuser}
    password: ${SPRING_DATASOURCE_PASSWORD:assetpass}
```

The format `${VAR_NAME:default_value}` means:
- Use environment variable `VAR_NAME` if set
- Otherwise use `default_value`

## Security Best Practices

1. **Never commit sensitive values to version control**
   - Add `.env` to `.gitignore`
   - Use placeholder values in documentation

2. **Use strong passwords in production**
   - Minimum 16 characters
   - Mix of uppercase, lowercase, numbers, and symbols
   - Use a password manager to generate

3. **Rotate credentials regularly**
   - Change database passwords periodically
   - Update all services that use the credentials

4. **Use secrets management in production**
   - AWS Secrets Manager
   - HashiCorp Vault
   - Kubernetes Secrets
   - Azure Key Vault

5. **Restrict database access**
   - Use firewall rules
   - Limit connections to specific IPs
   - Use SSL/TLS for database connections

## Environment-Specific Configuration

### Development
```bash
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/assetdb_dev
SPRING_JPA_SHOW_SQL=true
SPRING_JPA_HIBERNATE_DDL_AUTO=update
```

### Testing
```bash
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/assetdb_test
SPRING_JPA_SHOW_SQL=false
SPRING_JPA_HIBERNATE_DDL_AUTO=create-drop
```

### Production
```bash
SPRING_DATASOURCE_URL=jdbc:postgresql://prod-db.company.com:5432/assetdb
SPRING_JPA_SHOW_SQL=false
SPRING_JPA_HIBERNATE_DDL_AUTO=validate
```

## Troubleshooting

### Connection Refused
- Check `SPRING_DATASOURCE_URL` is correct
- Verify PostgreSQL is running
- Check firewall rules

### Authentication Failed
- Verify `SPRING_DATASOURCE_USERNAME` and `SPRING_DATASOURCE_PASSWORD`
- Check PostgreSQL user exists
- Verify user has correct permissions

### Database Not Found
- Check `POSTGRES_DB` matches database name in URL
- Verify database was created
- Check PostgreSQL logs

## Verification

To verify environment variables are set correctly:

```bash
# Check backend can connect to database
docker compose logs backend | grep "Started AssetManagementApplication"

# Check PostgreSQL is ready
docker compose logs postgres | grep "database system is ready"

# Test API endpoint
curl http://localhost:8080/api/employees
```

## Additional Resources

- [Spring Boot Externalized Configuration](https://docs.spring.io/spring-boot/docs/current/reference/html/features.html#features.external-config)
- [PostgreSQL Environment Variables](https://www.postgresql.org/docs/current/libpq-envars.html)
- [Docker Compose Environment Variables](https://docs.docker.com/compose/environment-variables/)
