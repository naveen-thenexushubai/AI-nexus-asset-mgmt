package com.company.asset.controller;

import com.company.asset.model.Employee;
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

import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class EmployeeControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        employeeRepository.deleteAll();
    }

    @Test
    void testGetAllEmployees_ReturnsEmptyList() throws Exception {
        mockMvc.perform(get("/api/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void testGetAllEmployees_ReturnsEmployeeList() throws Exception {
        // Create test employees
        Employee emp1 = createEmployee("John", "Doe", "john.doe@company.com");
        Employee emp2 = createEmployee("Jane", "Smith", "jane.smith@company.com");
        employeeRepository.save(emp1);
        employeeRepository.save(emp2);

        mockMvc.perform(get("/api/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].firstName", is("John")))
                .andExpect(jsonPath("$[1].firstName", is("Jane")));
    }

    @Test
    void testGetEmployeeById_ValidId_ReturnsEmployee() throws Exception {
        Employee employee = createEmployee("John", "Doe", "john.doe@company.com");
        Employee saved = employeeRepository.save(employee);

        mockMvc.perform(get("/api/employees/" + saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName", is("John")))
                .andExpect(jsonPath("$.lastName", is("Doe")))
                .andExpect(jsonPath("$.email", is("john.doe@company.com")));
    }

    @Test
    void testGetEmployeeById_InvalidId_ReturnsNotFound() throws Exception {
        mockMvc.perform(get("/api/employees/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testCreateEmployee_ValidData_ReturnsCreated() throws Exception {
        Employee employee = createEmployee("John", "Doe", "john.doe@company.com");

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(employee)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.firstName", is("John")))
                .andExpect(jsonPath("$.lastName", is("Doe")))
                .andExpect(jsonPath("$.email", is("john.doe@company.com")))
                .andExpect(jsonPath("$.id", notNullValue()));
    }

    @Test
    void testCreateEmployee_DuplicateEmail_ReturnsBadRequest() throws Exception {
        Employee employee1 = createEmployee("John", "Doe", "john.doe@company.com");
        employeeRepository.save(employee1);

        Employee employee2 = createEmployee("Jane", "Smith", "john.doe@company.com");

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(employee2)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testCreateEmployee_InvalidEmail_ReturnsBadRequest() throws Exception {
        Employee employee = createEmployee("John", "Doe", "invalid-email");

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(employee)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testUpdateEmployee_ValidData_ReturnsUpdated() throws Exception {
        Employee employee = createEmployee("John", "Doe", "john.doe@company.com");
        Employee saved = employeeRepository.save(employee);

        saved.setFirstName("Johnny");
        saved.setDepartment("IT");

        mockMvc.perform(put("/api/employees/" + saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(saved)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName", is("Johnny")))
                .andExpect(jsonPath("$.department", is("IT")));
    }

    @Test
    void testUpdateEmployee_InvalidId_ReturnsNotFound() throws Exception {
        Employee employee = createEmployee("John", "Doe", "john.doe@company.com");

        mockMvc.perform(put("/api/employees/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(employee)))
                .andExpect(status().isNotFound());
    }

    @Test
    void testDeleteEmployee_ValidId_ReturnsNoContent() throws Exception {
        Employee employee = createEmployee("John", "Doe", "john.doe@company.com");
        Employee saved = employeeRepository.save(employee);

        mockMvc.perform(delete("/api/employees/" + saved.getId()))
                .andExpect(status().isNoContent());

        // Verify employee is soft deleted (status set to INACTIVE)
        Employee deleted = employeeRepository.findById(saved.getId()).orElse(null);
        assert deleted != null;
        assert "INACTIVE".equals(deleted.getStatus());
    }

    @Test
    void testDeleteEmployee_InvalidId_ReturnsNotFound() throws Exception {
        mockMvc.perform(delete("/api/employees/999"))
                .andExpect(status().isNotFound());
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
}
