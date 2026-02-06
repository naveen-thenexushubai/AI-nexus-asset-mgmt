package com.company.asset.repository;

import com.company.asset.model.Asset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AssetRepository extends JpaRepository<Asset, Long> {
    
    List<Asset> findByStatus(String status);
    
    List<Asset> findByCategory(String category);
}
