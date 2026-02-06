package com.company.asset.controller;

import com.company.asset.dto.LoginRequest;
import com.company.asset.dto.LoginResponse;
import com.company.asset.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "1. Authentication", description = """
    Authentication endpoints for user login and logout.
    
    **Default Users:**
    - Admin: username=`admin`, password=`admin123` (ADMIN role - full access)
    - User: username=`user`, password=`user123` (USER role - read-only)
    
    **How to use:**
    1. Call POST /api/auth/login with credentials
    2. Copy the token from the response
    3. Click 'Authorize' button at the top
    4. Enter: Bearer <your-token>
    5. Now you can access protected endpoints
    """)
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:80"})
public class AuthController {
    
    @Autowired
    private AuthService authService;
    
    @PostMapping("/login")
    @Operation(
        summary = "Login to get JWT token",
        description = """
            Authenticate with username and password to receive a JWT token.
            
            **Test Credentials:**
            - Admin: `admin` / `admin123` (Full access to all operations)
            - User: `user` / `user123` (Read-only access)
            
            **Response includes:**
            - JWT token (valid for 24 hours)
            - Username
            - User role (ADMIN or USER)
            
            **Use the token:**
            After login, copy the token and click 'Authorize' button above to use it in other API calls.
            """,
        security = {} // Login endpoint doesn't require authentication
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Login successful - JWT token returned",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = LoginResponse.class),
                examples = @ExampleObject(
                    value = """
                        {
                          "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
                          "username": "admin",
                          "role": "ADMIN"
                        }
                        """
                )
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid credentials",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                        {
                          "error": "Invalid username or password"
                        }
                        """
                )
            )
        )
    })
    public ResponseEntity<?> login(
        @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Login credentials",
            required = true,
            content = @Content(
                schema = @Schema(implementation = LoginRequest.class),
                examples = {
                    @ExampleObject(
                        name = "Admin Login",
                        value = """
                            {
                              "username": "admin",
                              "password": "admin123"
                            }
                            """,
                        description = "Login as admin user (full access)"
                    ),
                    @ExampleObject(
                        name = "User Login",
                        value = """
                            {
                              "username": "user",
                              "password": "user123"
                            }
                            """,
                        description = "Login as regular user (read-only)"
                    )
                }
            )
        )
        @Valid @RequestBody LoginRequest loginRequest) {
        try {
            LoginResponse response = authService.login(loginRequest);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }
    
    @PostMapping("/logout")
    @Operation(
        summary = "Logout current user",
        description = """
            Logout the current user. Since JWT is stateless, the actual logout is handled 
            on the client side by removing the token from storage.
            
            This endpoint is provided for consistency and can be used to perform any 
            server-side cleanup if needed in the future.
            """,
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Logout successful",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                        {
                          "message": "Logged out successfully"
                        }
                        """
                )
            )
        )
    })
    public ResponseEntity<?> logout() {
        // JWT is stateless, so logout is handled on client side by removing the token
        return ResponseEntity.ok(new MessageResponse("Logged out successfully"));
    }
    
    // Helper classes for responses
    static class ErrorResponse {
        private String error;
        
        public ErrorResponse(String error) {
            this.error = error;
        }
        
        public String getError() {
            return error;
        }
        
        public void setError(String error) {
            this.error = error;
        }
    }
    
    static class MessageResponse {
        private String message;
        
        public MessageResponse(String message) {
            this.message = message;
        }
        
        public String getMessage() {
            return message;
        }
        
        public void setMessage(String message) {
            this.message = message;
        }
    }
}
