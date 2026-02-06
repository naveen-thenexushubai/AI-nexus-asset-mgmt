package com.company.asset.service;

import com.company.asset.model.Asset;
import com.company.asset.model.AssetAssignment;
import com.company.asset.model.Employee;
import com.company.asset.repository.AssetAssignmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class AssetAssignmentService {

    @Autowired
    private AssetAssignmentRepository assignmentRepository;

    @Autowired
    private AssetService assetService;

    @Autowired
    private EmployeeService employeeService;

    public List<AssetAssignment> getAllAssignments() {
        return assignmentRepository.findAll();
    }

    @Transactional
    public AssetAssignment assignAsset(Long employeeId, Long assetId, String notes) {
        // Get employee and asset
        Employee employee = employeeService.getEmployeeById(employeeId);
        Asset asset = assetService.getAssetById(assetId);
        
        // Validate employee status
        if (!"ACTIVE".equals(employee.getStatus())) {
            throw new RuntimeException("Cannot assign asset to inactive employee");
        }
        
        // Validate asset status
        if (!"AVAILABLE".equals(asset.getStatus())) {
            throw new RuntimeException("Asset is not available for assignment. Current status: " + asset.getStatus());
        }
        
        // Create assignment
        AssetAssignment assignment = new AssetAssignment();
        assignment.setEmployee(employee);
        assignment.setAsset(asset);
        assignment.setAssignedDate(LocalDate.now());
        assignment.setNotes(notes);
        assignment.setStatus("ACTIVE");
        
        // Update asset status
        asset.setStatus("ASSIGNED");
        assetService.updateAsset(assetId, asset);
        
        // Save assignment
        return assignmentRepository.save(assignment);
    }

    @Transactional
    public AssetAssignment returnAsset(Long assignmentId) {
        AssetAssignment assignment = assignmentRepository.findById(assignmentId)
            .orElseThrow(() -> new RuntimeException("Assignment not found with id: " + assignmentId));
        
        // Update assignment
        assignment.setReturnDate(LocalDate.now());
        assignment.setStatus("RETURNED");
        
        // Update asset status
        Asset asset = assignment.getAsset();
        asset.setStatus("AVAILABLE");
        assetService.updateAsset(asset.getId(), asset);
        
        // Save assignment
        return assignmentRepository.save(assignment);
    }

    public List<AssetAssignment> getEmployeeAssignments(Long employeeId) {
        return assignmentRepository.findByEmployeeId(employeeId);
    }

    public List<AssetAssignment> getAssetAssignments(Long assetId) {
        return assignmentRepository.findByAssetId(assetId);
    }
}
