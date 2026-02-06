package com.company.asset.config;

import com.company.asset.model.User;
import com.company.asset.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
    
    @Autowired
    private AuthService authService;
    
    @Override
    public void run(String... args) throws Exception {
        try {
            // Create default admin user if it doesn't exist
            authService.createUser("admin", "admin123", "System Administrator", User.Role.ADMIN);
            System.out.println("Default admin user created: username=admin, password=admin123");
        } catch (RuntimeException e) {
            // User already exists
            System.out.println("Default admin user already exists");
        }
        
        try {
            // Create a demo regular user
            authService.createUser("user", "user123", "Demo User", User.Role.USER);
            System.out.println("Demo user created: username=user, password=user123");
        } catch (RuntimeException e) {
            // User already exists
            System.out.println("Demo user already exists");
        }
    }
}
