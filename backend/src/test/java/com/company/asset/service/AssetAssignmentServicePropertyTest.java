package com.company.asset.service;

import com.company.asset.model.Asset;
import com.company.asset.model.AssetAssignment;
import com.company.asset.model.Employee;
import com.company.asset.repository.AssetAssignmentRepository;
import com.company.asset.repository.AssetRepository;
import com.company.asset.repository.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Property-based tests for AssetAssignmentService
 */
@SpringBootTest
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
public class AssetAssignmentServicePropertyTest {

    @Autowired
    private AssetAssignmentService assignmentService;

    @Autowired
    private AssetService assetService;

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private AssetAssignmentRepository assignmentRepository;

    @Autowired
    private AssetRepository assetRepository;

    @Autowired
    private EmployeeRepository employeeRepository;
    
    private Random random = new Random();

    /**
     * Property 3: Asset Status Transition on Assignment
     * Validates: Requirements 3.5
     * 
     * Property: When an asset is assigned to an employee, the asset status must change 
     * from AVAILABLE to ASSIGNED.
     * This test runs 100 iterations with random asset and employee data.
     */
    @Test
    void assetStatusTransitionOnAssignment() {
        int successfulTests = 0;
        
        for (int i = 0; i < 100; i++) {
            try {
                // Clean database for each iteration
                assignmentRepository.deleteAll();
                assetRepository.deleteAll();
                employeeRepository.deleteAll();
                
                // Create an employee with ACTIVE status
                Employee employee = generateRandomEmployee();
                employee.setStatus("ACTIVE");
                Employee createdEmployee = employeeService.createEmployee(employee);
                assertNotNull(createdEmployee.getId(), "Employee should be created with an ID");
                
                // Create an asset with AVAILABLE status
                Asset asset = generateRandomAsset();
                asset.setStatus("AVAILABLE");
                Asset createdAsset = assetService.createAsset(asset);
                assertNotNull(createdAsset.getId(), "Asset should be created with an ID");
                assertEquals("AVAILABLE", createdAsset.getStatus(), "Asset should initially be AVAILABLE");
                
                // Assign the asset to the employee
                String notes = "Test assignment " + i;
                AssetAssignment assignment = assignmentService.assignAsset(
                    createdEmployee.getId(), 
                    createdAsset.getId(), 
                    notes
                );
                
                // Verify assignment was created successfully
                assertNotNull(assignment, "Assignment should be created");
                assertNotNull(assignment.getId(), "Assignment should have an ID");
                assertEquals("ACTIVE", assignment.getStatus(), "Assignment status should be ACTIVE");
                assertEquals(notes, assignment.getNotes(), "Assignment notes should match");
                assertNotNull(assignment.getAssignedDate(), "Assignment should have an assigned date");
                assertNull(assignment.getReturnDate(), "Assignment should not have a return date yet");
                
                // Verify asset status changed to ASSIGNED
                Asset updatedAsset = assetService.getAssetById(createdAsset.getId());
                assertEquals("ASSIGNED", updatedAsset.getStatus(), 
                    "Asset status should be ASSIGNED after assignment");
                
                // Verify the assignment references are correct
                assertEquals(createdEmployee.getId(), assignment.getEmployee().getId(), 
                    "Assignment should reference the correct employee");
                assertEquals(createdAsset.getId(), assignment.getAsset().getId(), 
                    "Assignment should reference the correct asset");
                
                successfulTests++;
            } catch (Exception e) {
                // Log unexpected exceptions for debugging
                System.err.println("Test iteration " + i + " failed: " + e.getMessage());
                throw e;
            }
        }
        
        // Ensure all 100 tests passed
        assertEquals(100, successfulTests, 
            "All 100 property tests should pass. Passed: " + successfulTests);
    }

    /**
     * Property 4: Asset Status Transition on Return
     * Validates: Requirements 4.2
     *
     * Property: When an asset is returned, the asset status must change from ASSIGNED to AVAILABLE.
     * This test runs 100 iterations with random assignment data.
     */
    @Test
    void assetStatusTransitionOnReturn() {
        int successfulTests = 0;

        for (int i = 0; i < 100; i++) {
            try {
                // Clean database for each iteration
                assignmentRepository.deleteAll();
                assetRepository.deleteAll();
                employeeRepository.deleteAll();

                // Create an employee with ACTIVE status
                Employee employee = generateRandomEmployee();
                employee.setStatus("ACTIVE");
                Employee createdEmployee = employeeService.createEmployee(employee);
                assertNotNull(createdEmployee.getId(), "Employee should be created with an ID");

                // Create an asset with AVAILABLE status
                Asset asset = generateRandomAsset();
                asset.setStatus("AVAILABLE");
                Asset createdAsset = assetService.createAsset(asset);
                assertNotNull(createdAsset.getId(), "Asset should be created with an ID");
                assertEquals("AVAILABLE", createdAsset.getStatus(), "Asset should initially be AVAILABLE");

                // Assign the asset to the employee
                String notes = "Test assignment for return " + i;
                AssetAssignment assignment = assignmentService.assignAsset(
                    createdEmployee.getId(),
                    createdAsset.getId(),
                    notes
                );

                // Verify assignment was created and asset is ASSIGNED
                assertNotNull(assignment, "Assignment should be created");
                assertNotNull(assignment.getId(), "Assignment should have an ID");
                assertEquals("ACTIVE", assignment.getStatus(), "Assignment status should be ACTIVE");
                assertNull(assignment.getReturnDate(), "Assignment should not have a return date yet");

                Asset assignedAsset = assetService.getAssetById(createdAsset.getId());
                assertEquals("ASSIGNED", assignedAsset.getStatus(),
                    "Asset status should be ASSIGNED before return");

                // Mark the assignment as returned
                AssetAssignment returnedAssignment = assignmentService.returnAsset(assignment.getId());

                // Verify assignment status changed to RETURNED
                assertNotNull(returnedAssignment, "Returned assignment should not be null");
                assertEquals("RETURNED", returnedAssignment.getStatus(),
                    "Assignment status should be RETURNED after return");

                // Verify return date is set
                assertNotNull(returnedAssignment.getReturnDate(),
                    "Return date should be set after return");

                // Verify return date is not before assigned date
                assertFalse(returnedAssignment.getReturnDate().isBefore(returnedAssignment.getAssignedDate()),
                    "Return date should not be before assigned date");

                // Verify asset status changed to AVAILABLE
                Asset returnedAsset = assetService.getAssetById(createdAsset.getId());
                assertEquals("AVAILABLE", returnedAsset.getStatus(),
                    "Asset status should be AVAILABLE after return");

                successfulTests++;
            } catch (Exception e) {
                // Log unexpected exceptions for debugging
                System.err.println("Test iteration " + i + " failed: " + e.getMessage());
                throw e;
            }
        }

        // Ensure all 100 tests passed
        assertEquals(100, successfulTests,
            "All 100 property tests should pass. Passed: " + successfulTests);
    }

    /**
     * Property 5: Assignment Date Consistency
     * Validates: Requirements 3.7, 4.3
     *
     * Property: For any assignment, the assigned_date must be set when created, and return_date 
     * must be set only when status is RETURNED. Additionally, return_date must be >= assigned_date.
     * This test runs 100 iterations with random assignment data.
     */
    @Test
    void assignmentDateConsistency() {
        int successfulTests = 0;

        for (int i = 0; i < 100; i++) {
            try {
                // Clean database for each iteration
                assignmentRepository.deleteAll();
                assetRepository.deleteAll();
                employeeRepository.deleteAll();

                // Create an employee with ACTIVE status
                Employee employee = generateRandomEmployee();
                employee.setStatus("ACTIVE");
                Employee createdEmployee = employeeService.createEmployee(employee);
                assertNotNull(createdEmployee.getId(), "Employee should be created with an ID");

                // Create an asset with AVAILABLE status
                Asset asset = generateRandomAsset();
                asset.setStatus("AVAILABLE");
                Asset createdAsset = assetService.createAsset(asset);
                assertNotNull(createdAsset.getId(), "Asset should be created with an ID");

                // Create assignment
                String notes = "Test assignment for date consistency " + i;
                AssetAssignment assignment = assignmentService.assignAsset(
                    createdEmployee.getId(),
                    createdAsset.getId(),
                    notes
                );

                // Verify assigned_date is not null when assignment is created
                assertNotNull(assignment.getAssignedDate(),
                    "Assigned date must be set when assignment is created");

                // Verify return_date is null when assignment is created
                assertNull(assignment.getReturnDate(),
                    "Return date must be null when assignment is created");

                // Verify assignment status is ACTIVE
                assertEquals("ACTIVE", assignment.getStatus(),
                    "Assignment status should be ACTIVE when created");

                // Mark assignment as returned
                AssetAssignment returnedAssignment = assignmentService.returnAsset(assignment.getId());

                // Verify return_date is not null after return
                assertNotNull(returnedAssignment.getReturnDate(),
                    "Return date must be set when assignment is returned");

                // Verify return_date >= assigned_date
                assertFalse(returnedAssignment.getReturnDate().isBefore(returnedAssignment.getAssignedDate()),
                    "Return date must be greater than or equal to assigned date");

                // Verify assignment status is RETURNED
                assertEquals("RETURNED", returnedAssignment.getStatus(),
                    "Assignment status should be RETURNED after return");

                successfulTests++;
            } catch (Exception e) {
                // Log unexpected exceptions for debugging
                System.err.println("Test iteration " + i + " failed: " + e.getMessage());
                throw e;
            }
        }

        // Ensure all 100 tests passed
        assertEquals(100, successfulTests,
            "All 100 property tests should pass. Passed: " + successfulTests);
    }

    /**
     * Property 6: Only Available Assets Can Be Assigned
     * Validates: Requirements 3.1
     *
     * Property: An asset can only be assigned if its status is AVAILABLE.
     * Assets with status ASSIGNED, MAINTENANCE, or RETIRED cannot be assigned.
     * This test runs 100 iterations with random asset statuses.
     */
    @Test
    void onlyAvailableAssetsCanBeAssigned() {
        int successfulTests = 0;
        String[] invalidStatuses = {"ASSIGNED", "MAINTENANCE", "RETIRED"};

        for (int i = 0; i < 100; i++) {
            try {
                // Clean database for each iteration
                assignmentRepository.deleteAll();
                assetRepository.deleteAll();
                employeeRepository.deleteAll();

                // Create an employee with ACTIVE status
                Employee employee = generateRandomEmployee();
                employee.setStatus("ACTIVE");
                Employee createdEmployee = employeeService.createEmployee(employee);
                assertNotNull(createdEmployee.getId(), "Employee should be created with an ID");

                // Create an asset with a non-AVAILABLE status
                Asset asset = generateRandomAsset();
                String invalidStatus = invalidStatuses[i % invalidStatuses.length];
                asset.setStatus(invalidStatus);
                Asset createdAsset = assetService.createAsset(asset);
                assertNotNull(createdAsset.getId(), "Asset should be created with an ID");
                assertEquals(invalidStatus, createdAsset.getStatus(),
                    "Asset should have status: " + invalidStatus);

                // Attempt to assign the asset to the employee
                String notes = "Test assignment attempt " + i;
                Exception exception = assertThrows(RuntimeException.class, () -> {
                    assignmentService.assignAsset(
                        createdEmployee.getId(),
                        createdAsset.getId(),
                        notes
                    );
                }, "Assignment should fail when asset status is " + invalidStatus);

                // Verify the exception message indicates the asset is not available
                String exceptionMessage = exception.getMessage();
                assertTrue(exceptionMessage.contains("not available") ||
                          exceptionMessage.contains("status"),
                    "Exception message should indicate asset is not available. Got: " + exceptionMessage);

                // Verify asset status did not change
                Asset unchangedAsset = assetService.getAssetById(createdAsset.getId());
                assertEquals(invalidStatus, unchangedAsset.getStatus(),
                    "Asset status should remain " + invalidStatus + " after failed assignment");

                // Verify no assignment was created
                List<AssetAssignment> assignments = assignmentService.getAssetAssignments(createdAsset.getId());
                assertTrue(assignments.isEmpty(),
                    "No assignment should be created when asset is not available");

                successfulTests++;
            } catch (Exception e) {
                // Log unexpected exceptions for debugging
                System.err.println("Test iteration " + i + " failed: " + e.getMessage());
                throw e;
            }
        }

        // Ensure all 100 tests passed
        assertEquals(100, successfulTests,
            "All 100 property tests should pass. Passed: " + successfulTests);
    }

    /**
     * Property 9: Assignment History Integrity
     * Validates: Requirements 3.3, 3.4
     *
     * Property: Assignment history for an employee or asset must include all past and current assignments.
     * This test runs 100 iterations with random numbers of assignments.
     */
    @Test
    void assignmentHistoryIntegrity() {
        int successfulTests = 0;

        for (int i = 0; i < 100; i++) {
            try {
                // Clean database for each iteration
                assignmentRepository.deleteAll();
                assetRepository.deleteAll();
                employeeRepository.deleteAll();

                // Create an employee with ACTIVE status
                Employee employee = generateRandomEmployee();
                employee.setStatus("ACTIVE");
                Employee createdEmployee = employeeService.createEmployee(employee);
                assertNotNull(createdEmployee.getId(), "Employee should be created with an ID");

                // Create random number of assets (between 2 and 5)
                int numberOfAssets = 2 + random.nextInt(4);
                Asset[] assets = new Asset[numberOfAssets];
                
                for (int j = 0; j < numberOfAssets; j++) {
                    Asset asset = generateRandomAsset();
                    asset.setStatus("AVAILABLE");
                    assets[j] = assetService.createAsset(asset);
                    assertNotNull(assets[j].getId(), "Asset " + j + " should be created with an ID");
                }

                // Create assignments for each asset to the employee
                AssetAssignment[] assignments = new AssetAssignment[numberOfAssets];
                for (int j = 0; j < numberOfAssets; j++) {
                    String notes = "Assignment " + j + " for iteration " + i;
                    assignments[j] = assignmentService.assignAsset(
                        createdEmployee.getId(),
                        assets[j].getId(),
                        notes
                    );
                    assertNotNull(assignments[j].getId(), "Assignment " + j + " should be created");
                }

                // Return some assignments randomly (about half)
                int returnedCount = 0;
                for (int j = 0; j < numberOfAssets; j++) {
                    if (random.nextBoolean()) {
                        assignmentService.returnAsset(assignments[j].getId());
                        returnedCount++;
                    }
                }

                // Fetch assignment history for the employee
                List<AssetAssignment> employeeAssignments = assignmentService.getEmployeeAssignments(createdEmployee.getId());
                
                // Verify all assignments are returned for the employee
                assertNotNull(employeeAssignments, "Employee assignments should not be null");
                assertEquals(numberOfAssets, employeeAssignments.size(),
                    "Employee should have " + numberOfAssets + " assignments in history");

                // Verify each assignment is in the history
                for (int j = 0; j < numberOfAssets; j++) {
                    Long assignmentId = assignments[j].getId();
                    boolean found = employeeAssignments.stream()
                        .anyMatch(a -> a.getId().equals(assignmentId));
                    assertTrue(found, "Assignment " + assignmentId + " should be in employee history");
                }

                // Verify assignment statuses are correct
                long activeCount = employeeAssignments.stream()
                    .filter(a -> "ACTIVE".equals(a.getStatus()))
                    .count();
                long returnedCountInHistory = employeeAssignments.stream()
                    .filter(a -> "RETURNED".equals(a.getStatus()))
                    .count();
                
                assertEquals(numberOfAssets - returnedCount, activeCount,
                    "Number of ACTIVE assignments should match");
                assertEquals(returnedCount, returnedCountInHistory,
                    "Number of RETURNED assignments should match");

                // Test asset assignment history for each asset
                for (int j = 0; j < numberOfAssets; j++) {
                    List<AssetAssignment> assetAssignments = assignmentService.getAssetAssignments(assets[j].getId());
                    
                    // Verify the asset has exactly one assignment (to the employee)
                    assertNotNull(assetAssignments, "Asset assignments should not be null");
                    assertEquals(1, assetAssignments.size(),
                        "Asset " + j + " should have exactly 1 assignment in history");
                    
                    // Verify the assignment is the correct one
                    AssetAssignment assetAssignment = assetAssignments.get(0);
                    assertEquals(assignments[j].getId(), assetAssignment.getId(),
                        "Asset assignment ID should match");
                    assertEquals(createdEmployee.getId(), assetAssignment.getEmployee().getId(),
                        "Asset assignment should reference the correct employee");
                }

                successfulTests++;
            } catch (Exception e) {
                // Log unexpected exceptions for debugging
                System.err.println("Test iteration " + i + " failed: " + e.getMessage());
                throw e;
            }
        }

        // Ensure all 100 tests passed
        assertEquals(100, successfulTests,
            "All 100 property tests should pass. Passed: " + successfulTests);
    }


    
    private Employee generateRandomEmployee() {
        Employee employee = new Employee();
        employee.setFirstName(generateRandomString(5, 20));
        employee.setLastName(generateRandomString(5, 20));
        employee.setEmail(generateRandomString(5, 10) + "_" + System.nanoTime() + "@company.com");
        employee.setDepartment(randomFrom("Engineering", "HR", "Finance", "Marketing", "Sales"));
        employee.setDesignation(randomFrom("Software Engineer", "Manager", "Director", "Analyst", "Consultant"));
        employee.setJoiningDate(LocalDate.now().minusDays(random.nextInt(365)));
        employee.setStatus("ACTIVE");
        return employee;
    }
    
    private Asset generateRandomAsset() {
        Asset asset = new Asset();
        asset.setAssetTag(generateRandomString(5, 10).toUpperCase() + "_" + System.nanoTime());
        asset.setName(generateRandomString(10, 30));
        asset.setCategory(randomFrom("LAPTOP", "MONITOR", "PHONE", "LICENSE", "KEYBOARD", "MOUSE", "HEADSET", "OTHER"));
        asset.setBrand(randomFrom("Apple", "Dell", "HP", "Lenovo", "Microsoft", "Samsung", "LG"));
        asset.setModel(generateRandomString(5, 20));
        asset.setSerialNumber(generateRandomString(10, 20).toUpperCase());
        asset.setPurchaseDate(LocalDate.now().minusDays(random.nextInt(365)));
        asset.setPurchasePrice(new BigDecimal(500 + random.nextInt(3000)));
        asset.setStatus("AVAILABLE");
        return asset;
    }
    
    private String generateRandomString(int minLength, int maxLength) {
        int length = minLength + random.nextInt(maxLength - minLength + 1);
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append((char) ('a' + random.nextInt(26)));
        }
        return sb.toString();
    }
    
    private String randomFrom(String... options) {
        return options[random.nextInt(options.length)];
    }
}
