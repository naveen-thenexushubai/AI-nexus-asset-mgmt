package com.company.asset.controller;

import com.company.asset.model.Asset;
import com.company.asset.model.AssetAssignment;
import com.company.asset.model.Employee;
import com.company.asset.repository.AssetAssignmentRepository;
import com.company.asset.repository.AssetRepository;
import com.company.asset.repository.EmployeeRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AssetAssignmentControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AssetAssignmentRepository assignmentRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private AssetRepository assetRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        assignmentRepository.deleteAll();
        assetRepository.deleteAll();
        employeeRepository.deleteAll();
    }

    @Test
    void testGetAllAssignments_ReturnsEmptyList() throws Exception {
        mockMvc.perform(get("/api/assignments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void testGetAllAssignments_ReturnsAssignmentList() throws Exception {
        Employee employee = createAndSaveEmployee("John", "Doe", "john.doe@company.com");
        Asset asset1 = createAndSaveAsset("LAP-001", "MacBook Pro");
        Asset asset2 = createAndSaveAsset("LAP-002", "Dell XPS");

        AssetAssignment assignment1 = createAssignment(employee, asset1);
        AssetAssignment assignment2 = createAssignment(employee, asset2);
        assignmentRepository.save(assignment1);
        assignmentRepository.save(assignment2);

        mockMvc.perform(get("/api/assignments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void testCreateAssignment_ValidData_ReturnsCreated() throws Exception {
        Employee employee = createAndSaveEmployee("John", "Doe", "john.doe@company.com");
        Asset asset = createAndSaveAsset("LAP-001", "MacBook Pro");

        Map<String, Object> request = new HashMap<>();
        request.put("employeeId", employee.getId());
        request.put("assetId", asset.getId());
        request.put("notes", "Assigned for development work");

        mockMvc.perform(post("/api/assignments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.employee.id", is(employee.getId().intValue())))
                .andExpect(jsonPath("$.asset.id", is(asset.getId().intValue())))
                .andExpect(jsonPath("$.status", is("ACTIVE")))
                .andExpect(jsonPath("$.assignedDate", notNullValue()));

        // Verify asset status changed to ASSIGNED
        Asset updatedAsset = assetRepository.findById(asset.getId()).orElse(null);
        assert updatedAsset != null;
        assert "ASSIGNED".equals(updatedAsset.getStatus());
    }

    @Test
    void testCreateAssignment_AssetNotAvailable_ReturnsBadRequest() throws Exception {
        Employee employee = createAndSaveEmployee("John", "Doe", "john.doe@company.com");
        Asset asset = createAndSaveAsset("LAP-001", "MacBook Pro");
        asset.setStatus("ASSIGNED");
        assetRepository.save(asset);

        Map<String, Object> request = new HashMap<>();
        request.put("employeeId", employee.getId());
        request.put("assetId", asset.getId());
        request.put("notes", "Test assignment");

        mockMvc.perform(post("/api/assignments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testCreateAssignment_EmployeeNotActive_ReturnsBadRequest() throws Exception {
        Employee employee = createAndSaveEmployee("John", "Doe", "john.doe@company.com");
        employee.setStatus("INACTIVE");
        employeeRepository.save(employee);

        Asset asset = createAndSaveAsset("LAP-001", "MacBook Pro");

        Map<String, Object> request = new HashMap<>();
        request.put("employeeId", employee.getId());
        request.put("assetId", asset.getId());
        request.put("notes", "Test assignment");

        mockMvc.perform(post("/api/assignments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testCreateAssignment_InvalidEmployeeId_ReturnsBadRequest() throws Exception {
        Asset asset = createAndSaveAsset("LAP-001", "MacBook Pro");

        Map<String, Object> request = new HashMap<>();
        request.put("employeeId", 999L);
        request.put("assetId", asset.getId());
        request.put("notes", "Test assignment");

        mockMvc.perform(post("/api/assignments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testCreateAssignment_InvalidAssetId_ReturnsBadRequest() throws Exception {
        Employee employee = createAndSaveEmployee("John", "Doe", "john.doe@company.com");

        Map<String, Object> request = new HashMap<>();
        request.put("employeeId", employee.getId());
        request.put("assetId", 999L);
        request.put("notes", "Test assignment");

        mockMvc.perform(post("/api/assignments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testReturnAsset_ValidId_ReturnsUpdated() throws Exception {
        Employee employee = createAndSaveEmployee("John", "Doe", "john.doe@company.com");
        Asset asset = createAndSaveAsset("LAP-001", "MacBook Pro");
        asset.setStatus("ASSIGNED");
        assetRepository.save(asset);

        AssetAssignment assignment = createAssignment(employee, asset);
        assignment.setStatus("ACTIVE");
        AssetAssignment saved = assignmentRepository.save(assignment);

        mockMvc.perform(put("/api/assignments/" + saved.getId() + "/return"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("RETURNED")))
                .andExpect(jsonPath("$.returnDate", notNullValue()));

        // Verify asset status changed to AVAILABLE
        Asset updatedAsset = assetRepository.findById(asset.getId()).orElse(null);
        assert updatedAsset != null;
        assert "AVAILABLE".equals(updatedAsset.getStatus());
    }

    @Test
    void testReturnAsset_InvalidId_ReturnsNotFound() throws Exception {
        mockMvc.perform(put("/api/assignments/999/return"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetEmployeeAssignments_ValidId_ReturnsAssignments() throws Exception {
        Employee employee = createAndSaveEmployee("John", "Doe", "john.doe@company.com");
        Asset asset1 = createAndSaveAsset("LAP-001", "MacBook Pro");
        Asset asset2 = createAndSaveAsset("LAP-002", "Dell XPS");

        AssetAssignment assignment1 = createAssignment(employee, asset1);
        AssetAssignment assignment2 = createAssignment(employee, asset2);
        assignmentRepository.save(assignment1);
        assignmentRepository.save(assignment2);

        mockMvc.perform(get("/api/assignments/employee/" + employee.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void testGetEmployeeAssignments_NoAssignments_ReturnsEmptyList() throws Exception {
        Employee employee = createAndSaveEmployee("John", "Doe", "john.doe@company.com");

        mockMvc.perform(get("/api/assignments/employee/" + employee.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    private Employee createAndSaveEmployee(String firstName, String lastName, String email) {
        Employee employee = new Employee();
        employee.setFirstName(firstName);
        employee.setLastName(lastName);
        employee.setEmail(email);
        employee.setDepartment("Engineering");
        employee.setDesignation("Software Engineer");
        employee.setJoiningDate(LocalDate.now());
        employee.setStatus("ACTIVE");
        return employeeRepository.save(employee);
    }

    private Asset createAndSaveAsset(String assetTag, String name) {
        Asset asset = new Asset();
        asset.setAssetTag(assetTag);
        asset.setName(name);
        asset.setCategory("LAPTOP");
        asset.setBrand("Apple");
        asset.setModel("MacBook Pro M3");
        asset.setSerialNumber("C02XYZ123");
        asset.setPurchaseDate(LocalDate.now());
        asset.setPurchasePrice(new BigDecimal("2499.99"));
        asset.setStatus("AVAILABLE");
        return assetRepository.save(asset);
    }

    private AssetAssignment createAssignment(Employee employee, Asset asset) {
        AssetAssignment assignment = new AssetAssignment();
        assignment.setEmployee(employee);
        assignment.setAsset(asset);
        assignment.setAssignedDate(LocalDate.now());
        assignment.setStatus("ACTIVE");
        assignment.setNotes("Test assignment");
        return assignment;
    }
}
