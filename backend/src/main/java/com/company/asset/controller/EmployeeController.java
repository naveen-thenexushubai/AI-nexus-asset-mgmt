package com.company.asset.controller;

import com.company.asset.model.Employee;
import com.company.asset.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
@Tag(name = "2. Employee Management", description = """
    APIs for managing employee records.
    
    **Access Control:**
    - GET operations: Available to all authenticated users (ADMIN and USER)
    - POST/PUT/DELETE operations: Restricted to ADMIN role only
    
    **Note:** You must be logged in and provide a valid JWT token to access these endpoints.
    """)
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    @Operation(
        summary = "Get all employees",
        description = """
            Retrieve a list of all employees in the system.
            
            **Access:** ADMIN and USER roles
            **Authentication:** Required (JWT token)
            """
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved list of employees",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = Employee.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized - Invalid or missing JWT token", content = @Content),
        @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    @GetMapping
    public ResponseEntity<List<Employee>> getAllEmployees() {
        try {
            List<Employee> employees = employeeService.getAllEmployees();
            return ResponseEntity.ok(employees);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Operation(
        summary = "Get employee by ID",
        description = """
            Retrieve a specific employee by their ID.
            
            **Access:** ADMIN and USER roles
            **Authentication:** Required (JWT token)
            """
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved employee",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = Employee.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized - Invalid or missing JWT token", content = @Content),
        @ApiResponse(responseCode = "404", description = "Employee not found", content = @Content),
        @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<Employee> getEmployeeById(
        @Parameter(description = "ID of the employee to retrieve", required = true) @PathVariable Long id) {
        try {
            Employee employee = employeeService.getEmployeeById(id);
            return ResponseEntity.ok(employee);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Operation(
        summary = "Create new employee",
        description = """
            Create a new employee with the provided information.
            
            **Access:** ADMIN role ONLY
            **Authentication:** Required (JWT token with ADMIN role)
            
            **Note:** USER role will receive 403 Forbidden error.
            """
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Employee created successfully",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = Employee.class))),
        @ApiResponse(responseCode = "400", description = "Invalid input or duplicate email", content = @Content),
        @ApiResponse(responseCode = "401", description = "Unauthorized - Invalid or missing JWT token", content = @Content),
        @ApiResponse(responseCode = "403", description = "Forbidden - ADMIN role required", content = @Content),
        @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    @PostMapping
    public ResponseEntity<?> createEmployee(
        @Parameter(description = "Employee object to create", required = true) @RequestBody Employee employee) {
        try {
            Employee createdEmployee = employeeService.createEmployee(employee);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdEmployee);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Operation(
        summary = "Update employee",
        description = """
            Update an existing employee's information.
            
            **Access:** ADMIN role ONLY
            **Authentication:** Required (JWT token with ADMIN role)
            
            **Note:** USER role will receive 403 Forbidden error.
            """
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Employee updated successfully",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = Employee.class))),
        @ApiResponse(responseCode = "400", description = "Invalid input", content = @Content),
        @ApiResponse(responseCode = "401", description = "Unauthorized - Invalid or missing JWT token", content = @Content),
        @ApiResponse(responseCode = "403", description = "Forbidden - ADMIN role required", content = @Content),
        @ApiResponse(responseCode = "404", description = "Employee not found", content = @Content),
        @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<?> updateEmployee(
        @Parameter(description = "ID of the employee to update", required = true) @PathVariable Long id,
        @Parameter(description = "Updated employee object", required = true) @RequestBody Employee employee) {
        try {
            Employee updatedEmployee = employeeService.updateEmployee(id, employee);
            return ResponseEntity.ok(updatedEmployee);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Operation(
        summary = "Delete employee",
        description = """
            Soft delete an employee by setting their status to INACTIVE.
            
            **Access:** ADMIN role ONLY
            **Authentication:** Required (JWT token with ADMIN role)
            
            **Note:** USER role will receive 403 Forbidden error.
            """
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Employee deleted successfully", content = @Content),
        @ApiResponse(responseCode = "401", description = "Unauthorized - Invalid or missing JWT token", content = @Content),
        @ApiResponse(responseCode = "403", description = "Forbidden - ADMIN role required", content = @Content),
        @ApiResponse(responseCode = "404", description = "Employee not found", content = @Content),
        @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteEmployee(
        @Parameter(description = "ID of the employee to delete", required = true) @PathVariable Long id) {
        try {
            employeeService.deleteEmployee(id);
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
