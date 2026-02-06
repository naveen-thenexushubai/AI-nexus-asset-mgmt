package com.company.asset.controller;

import com.company.asset.model.Asset;
import com.company.asset.model.AssetAssignment;
import com.company.asset.model.Employee;
import com.company.asset.repository.AssetAssignmentRepository;
import com.company.asset.repository.AssetRepository;
import com.company.asset.repository.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Property 7: Dashboard Metrics Accuracy
 * Validates: Requirements 5.1, 5.2, 5.3, 5.4
 * 
 * Property: Dashboard metrics must accurately reflect the current state of the database.
 * This test runs 100 iterations with random data configurations.
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
public class DashboardMetricsPropertyTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private AssetRepository assetRepository;

    @Autowired
    private AssetAssignmentRepository assignmentRepository;

    private Random random = new Random();

    @Test
    void dashboardMetricsAccuracy() throws Exception {
        int successfulTests = 0;

        for (int i = 0; i < 100; i++) {
            // Clean database for each iteration
            assignmentRepository.deleteAll();
            assetRepository.deleteAll();
            employeeRepository.deleteAll();

            // Generate random counts for this iteration
            int employeeCount = 1 + random.nextInt(20); // 1-20 employees
            int assetCount = 1 + random.nextInt(30); // 1-30 assets
            int assignedCount = random.nextInt(Math.min(employeeCount, assetCount) + 1); // 0 to min(employees, assets)

            // Create employees
            List<Employee> employees = new ArrayList<>();
            for (int j = 0; j < employeeCount; j++) {
                Employee employee = createEmployee("Employee" + i + "_" + j, "Test" + j, 
                    "emp" + i + "_" + j + "@test.com");
                employees.add(employeeRepository.save(employee));
            }

            // Create assets with different statuses
            List<Asset> assets = new ArrayList<>();
            int availableCount = 0;
            int actualAssignedCount = 0;
            
            for (int j = 0; j < assetCount; j++) {
                Asset asset = createAsset("TAG-" + i + "-" + j, "Asset" + j);
                
                // Determine status: some will be ASSIGNED, rest will be AVAILABLE or other statuses
                if (j < assignedCount) {
                    asset.setStatus("ASSIGNED");
                    actualAssignedCount++;
                } else {
                    // Mix of AVAILABLE and other statuses
                    String status = randomFrom("AVAILABLE", "AVAILABLE", "AVAILABLE", "MAINTENANCE", "RETIRED");
                    asset.setStatus(status);
                    if ("AVAILABLE".equals(status)) {
                        availableCount++;
                    }
                }
                
                assets.add(assetRepository.save(asset));
            }

            // Create assignments for ASSIGNED assets
            for (int j = 0; j < assignedCount && j < employees.size(); j++) {
                AssetAssignment assignment = new AssetAssignment();
                assignment.setEmployee(employees.get(j));
                assignment.setAsset(assets.get(j)); // These are the ASSIGNED assets
                assignment.setAssignedDate(LocalDate.now());
                assignment.setStatus("ACTIVE");
                assignment.setNotes("Test assignment " + j);
                assignmentRepository.save(assignment);
            }

            // Fetch employees via API
            String employeesJson = mockMvc.perform(get("/api/employees"))
                    .andExpect(status().isOk())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();

            // Fetch assets via API
            String assetsJson = mockMvc.perform(get("/api/assets"))
                    .andExpect(status().isOk())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();

            // Count employees from JSON
            int apiEmployeeCount = countJsonArrayElements(employeesJson);
            
            // Count total assets and assets by status from JSON
            int apiTotalAssets = countJsonArrayElements(assetsJson);
            int apiAssignedAssets = countAssetsByStatus(assetsJson, "ASSIGNED");
            int apiAvailableAssets = countAssetsByStatus(assetsJson, "AVAILABLE");

            // Verify metrics match database state
            boolean metricsMatch = 
                apiEmployeeCount == employeeCount &&
                apiTotalAssets == assetCount &&
                apiAssignedAssets == actualAssignedCount &&
                apiAvailableAssets == availableCount;

            if (metricsMatch) {
                successfulTests++;
            } else {
                System.err.println("Iteration " + i + " failed:");
                System.err.println("  Expected employees: " + employeeCount + ", Got: " + apiEmployeeCount);
                System.err.println("  Expected assets: " + assetCount + ", Got: " + apiTotalAssets);
                System.err.println("  Expected assigned: " + actualAssignedCount + ", Got: " + apiAssignedAssets);
                System.err.println("  Expected available: " + availableCount + ", Got: " + apiAvailableAssets);
            }
        }

        // Ensure all 100 tests passed
        assertTrue(successfulTests == 100,
            "All 100 property tests should pass. Passed: " + successfulTests);
    }

    private Employee createEmployee(String firstName, String lastName, String email) {
        Employee employee = new Employee();
        employee.setFirstName(firstName);
        employee.setLastName(lastName);
        employee.setEmail(email);
        employee.setDepartment("Engineering");
        employee.setDesignation("Software Engineer");
        employee.setJoiningDate(LocalDate.now());
        employee.setStatus("ACTIVE");
        return employee;
    }

    private Asset createAsset(String assetTag, String name) {
        Asset asset = new Asset();
        asset.setAssetTag(assetTag);
        asset.setName(name);
        asset.setCategory("LAPTOP");
        asset.setBrand("Dell");
        asset.setModel("Latitude");
        asset.setSerialNumber("SN" + System.nanoTime());
        asset.setPurchaseDate(LocalDate.now());
        asset.setPurchasePrice(new BigDecimal("1000.00"));
        asset.setStatus("AVAILABLE");
        return asset;
    }

    private String randomFrom(String... options) {
        return options[random.nextInt(options.length)];
    }

    /**
     * Simple JSON array element counter (counts opening braces for objects in array)
     */
    private int countJsonArrayElements(String json) {
        if (json == null || json.trim().equals("[]")) {
            return 0;
        }
        int count = 0;
        boolean inString = false;
        char prevChar = ' ';
        
        for (char c : json.toCharArray()) {
            if (c == '"' && prevChar != '\\') {
                inString = !inString;
            }
            if (!inString && c == '{') {
                count++;
            }
            prevChar = c;
        }
        return count;
    }

    /**
     * Count assets with specific status in JSON response
     */
    private int countAssetsByStatus(String json, String status) {
        if (json == null || json.trim().equals("[]")) {
            return 0;
        }
        
        // Simple pattern matching for "status":"ASSIGNED" or "status":"AVAILABLE"
        String pattern = "\"status\":\"" + status + "\"";
        int count = 0;
        int index = 0;
        
        while ((index = json.indexOf(pattern, index)) != -1) {
            count++;
            index += pattern.length();
        }
        
        return count;
    }
}
