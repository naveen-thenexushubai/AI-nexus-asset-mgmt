package com.company.asset.repository;

import com.company.asset.model.AssetAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AssetAssignmentRepository extends JpaRepository<AssetAssignment, Long> {
    
    List<AssetAssignment> findByEmployeeId(Long employeeId);
    
    List<AssetAssignment> findByAssetId(Long assetId);
    
    List<AssetAssignment> findByStatus(String status);
}
