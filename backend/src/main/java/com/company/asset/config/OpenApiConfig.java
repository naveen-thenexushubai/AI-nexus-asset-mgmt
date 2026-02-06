package com.company.asset.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "Ai Nexus Asset Management System API",
        version = "1.0.0",
        description = """
            RESTful API for managing company assets, employees, and asset assignments with role-based access control.
            
            ## Authentication
            This API uses JWT (JSON Web Token) for authentication. To access protected endpoints:
            1. Login using `/api/auth/login` with valid credentials
            2. Copy the JWT token from the response
            3. Click the 'Authorize' button above
            4. Enter: `Bearer <your-token>` (include the word 'Bearer' followed by a space)
            5. Click 'Authorize' and 'Close'
            
            ## Default Credentials
            - **Admin User**: username: `admin`, password: `admin123` (Full access)
            - **Regular User**: username: `user`, password: `user123` (Read-only access)
            
            ## Roles and Permissions
            - **ADMIN**: Full access to all endpoints (create, read, update, delete)
            - **USER**: Read-only access (can only view data)
            
            ## Modules
            ### Module 1: Authentication & Authorization
            - JWT-based authentication
            - Role-based access control (RBAC)
            - Secure password storage with BCrypt
            
            ### Module 2: Asset Management
            - Employee management
            - Asset tracking
            - Asset assignment management
            - Dashboard metrics
            """,
        contact = @Contact(
            name = "Ai Nexus Support",
            email = "support@ainexus.com"
        ),
        license = @License(
            name = "MIT License",
            url = "https://opensource.org/licenses/MIT"
        )
    ),
    servers = {
        @Server(
            description = "Local Development Server",
            url = "http://localhost:8080"
        ),
        @Server(
            description = "Docker Development Server",
            url = "http://localhost:8080"
        )
    },
    security = {
        @SecurityRequirement(name = "bearerAuth")
    }
)
@SecurityScheme(
    name = "bearerAuth",
    description = "JWT authentication. Login via /api/auth/login to get a token. Then use: Bearer <token>",
    scheme = "bearer",
    type = SecuritySchemeType.HTTP,
    bearerFormat = "JWT",
    in = SecuritySchemeIn.HEADER
)
public class OpenApiConfig {
}
