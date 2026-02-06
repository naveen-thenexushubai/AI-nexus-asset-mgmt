package com.company.asset.controller;

import com.company.asset.model.AssetAssignment;
import com.company.asset.service.AssetAssignmentService;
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
import java.util.Map;

@RestController
@RequestMapping("/api/assignments")
@Tag(name = "4. Asset Assignment Management", description = """
    APIs for managing asset assignments to employees.
    
    **Access Control:**
    - GET operations: Available to all authenticated users (ADMIN and USER)
    - POST/PUT operations: Restricted to ADMIN role only
    
    **Note:** You must be logged in and provide a valid JWT token to access these endpoints.
    """)
public class AssetAssignmentController {

    @Autowired
    private AssetAssignmentService assignmentService;

    @Operation(
        summary = "Get all assignments",
        description = """
            Retrieve a list of all asset assignments.
            
            **Access:** ADMIN and USER roles
            **Authentication:** Required (JWT token)
            """
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved list of assignments",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = AssetAssignment.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized - Invalid or missing JWT token", content = @Content),
        @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    @GetMapping
    public ResponseEntity<List<AssetAssignment>> getAllAssignments() {
        try {
            List<AssetAssignment> assignments = assignmentService.getAllAssignments();
            return ResponseEntity.ok(assignments);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Operation(
        summary = "Create new assignment",
        description = """
            Assign an available asset to an active employee.
            
            **Access:** ADMIN role ONLY
            **Authentication:** Required (JWT token with ADMIN role)
            
            **Note:** USER role will receive 403 Forbidden error.
            """
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Assignment created successfully",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = AssetAssignment.class))),
        @ApiResponse(responseCode = "400", description = "Invalid input or asset not available", content = @Content),
        @ApiResponse(responseCode = "401", description = "Unauthorized - Invalid or missing JWT token", content = @Content),
        @ApiResponse(responseCode = "403", description = "Forbidden - ADMIN role required", content = @Content),
        @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    @PostMapping
    public ResponseEntity<?> createAssignment(
        @Parameter(description = "Assignment request with employeeId, assetId, and optional notes", required = true) 
        @RequestBody Map<String, Object> request) {
        try {
            Long employeeId = Long.valueOf(request.get("employeeId").toString());
            Long assetId = Long.valueOf(request.get("assetId").toString());
            String notes = request.get("notes") != null ? request.get("notes").toString() : null;
            
            AssetAssignment assignment = assignmentService.assignAsset(employeeId, assetId, notes);
            return ResponseEntity.status(HttpStatus.CREATED).body(assignment);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Operation(
        summary = "Return asset",
        description = """
            Mark an assignment as returned and update asset status to AVAILABLE.
            
            **Access:** ADMIN role ONLY
            **Authentication:** Required (JWT token with ADMIN role)
            
            **Note:** USER role will receive 403 Forbidden error.
            """
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Asset returned successfully",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = AssetAssignment.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized - Invalid or missing JWT token", content = @Content),
        @ApiResponse(responseCode = "403", description = "Forbidden - ADMIN role required", content = @Content),
        @ApiResponse(responseCode = "404", description = "Assignment not found", content = @Content),
        @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    @PutMapping("/{id}/return")
    public ResponseEntity<?> returnAsset(
        @Parameter(description = "ID of the assignment to mark as returned", required = true) @PathVariable Long id) {
        try {
            AssetAssignment assignment = assignmentService.returnAsset(id);
            return ResponseEntity.ok(assignment);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Operation(
        summary = "Get employee assignments",
        description = """
            Retrieve all assignments for a specific employee.
            
            **Access:** ADMIN and USER roles
            **Authentication:** Required (JWT token)
            """
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved employee assignments",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = AssetAssignment.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized - Invalid or missing JWT token", content = @Content),
        @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    @GetMapping("/employee/{id}")
    public ResponseEntity<List<AssetAssignment>> getEmployeeAssignments(
        @Parameter(description = "ID of the employee", required = true) @PathVariable Long id) {
        try {
            List<AssetAssignment> assignments = assignmentService.getEmployeeAssignments(id);
            return ResponseEntity.ok(assignments);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
