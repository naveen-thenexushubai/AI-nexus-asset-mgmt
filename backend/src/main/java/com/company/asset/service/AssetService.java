package com.company.asset.service;

import com.company.asset.model.Asset;
import com.company.asset.repository.AssetRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AssetService {

    @Autowired
    private AssetRepository assetRepository;

    public List<Asset> getAllAssets() {
        return assetRepository.findAll();
    }

    public Asset getAssetById(Long id) {
        return assetRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Asset not found with id: " + id));
    }

    @Transactional
    public Asset createAsset(Asset asset) {
        try {
            return assetRepository.save(asset);
        } catch (DataIntegrityViolationException e) {
            if (e.getMessage().contains("asset_tag") || e.getMessage().contains("assetTag")) {
                throw new RuntimeException("Asset tag already exists: " + asset.getAssetTag());
            }
            throw e;
        }
    }

    @Transactional
    public Asset updateAsset(Long id, Asset assetDetails) {
        Asset asset = getAssetById(id);
        
        asset.setAssetTag(assetDetails.getAssetTag());
        asset.setName(assetDetails.getName());
        asset.setCategory(assetDetails.getCategory());
        asset.setBrand(assetDetails.getBrand());
        asset.setModel(assetDetails.getModel());
        asset.setSerialNumber(assetDetails.getSerialNumber());
        asset.setPurchaseDate(assetDetails.getPurchaseDate());
        asset.setPurchasePrice(assetDetails.getPurchasePrice());
        asset.setStatus(assetDetails.getStatus());
        
        try {
            return assetRepository.save(asset);
        } catch (DataIntegrityViolationException e) {
            if (e.getMessage().contains("asset_tag") || e.getMessage().contains("assetTag")) {
                throw new RuntimeException("Asset tag already exists: " + assetDetails.getAssetTag());
            }
            throw e;
        }
    }

    @Transactional
    public void deleteAsset(Long id) {
        Asset asset = getAssetById(id);
        assetRepository.delete(asset);
    }
}
