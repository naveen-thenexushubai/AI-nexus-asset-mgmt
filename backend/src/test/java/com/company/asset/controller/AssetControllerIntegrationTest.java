package com.company.asset.controller;

import com.company.asset.model.Asset;
import com.company.asset.repository.AssetRepository;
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

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AssetControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AssetRepository assetRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        assetRepository.deleteAll();
    }

    @Test
    void testGetAllAssets_ReturnsEmptyList() throws Exception {
        mockMvc.perform(get("/api/assets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void testGetAllAssets_ReturnsAssetList() throws Exception {
        Asset asset1 = createAsset("LAP-001", "MacBook Pro");
        Asset asset2 = createAsset("LAP-002", "Dell XPS");
        assetRepository.save(asset1);
        assetRepository.save(asset2);

        mockMvc.perform(get("/api/assets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].assetTag", is("LAP-001")))
                .andExpect(jsonPath("$[1].assetTag", is("LAP-002")));
    }

    @Test
    void testGetAssetById_ValidId_ReturnsAsset() throws Exception {
        Asset asset = createAsset("LAP-001", "MacBook Pro");
        Asset saved = assetRepository.save(asset);

        mockMvc.perform(get("/api/assets/" + saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assetTag", is("LAP-001")))
                .andExpect(jsonPath("$.name", is("MacBook Pro")))
                .andExpect(jsonPath("$.category", is("LAPTOP")));
    }

    @Test
    void testGetAssetById_InvalidId_ReturnsNotFound() throws Exception {
        mockMvc.perform(get("/api/assets/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testCreateAsset_ValidData_ReturnsCreated() throws Exception {
        Asset asset = createAsset("LAP-001", "MacBook Pro");

        mockMvc.perform(post("/api/assets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(asset)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.assetTag", is("LAP-001")))
                .andExpect(jsonPath("$.name", is("MacBook Pro")))
                .andExpect(jsonPath("$.id", notNullValue()));
    }

    @Test
    void testCreateAsset_DuplicateAssetTag_ReturnsBadRequest() throws Exception {
        Asset asset1 = createAsset("LAP-001", "MacBook Pro");
        assetRepository.save(asset1);

        Asset asset2 = createAsset("LAP-001", "Dell XPS");

        mockMvc.perform(post("/api/assets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(asset2)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testCreateAsset_MissingRequiredFields_ReturnsBadRequest() throws Exception {
        Asset asset = new Asset();
        asset.setAssetTag("LAP-001");
        // Missing name field

        mockMvc.perform(post("/api/assets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(asset)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testUpdateAsset_ValidData_ReturnsUpdated() throws Exception {
        Asset asset = createAsset("LAP-001", "MacBook Pro");
        Asset saved = assetRepository.save(asset);

        saved.setName("MacBook Pro M3");
        saved.setStatus("MAINTENANCE");

        mockMvc.perform(put("/api/assets/" + saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(saved)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("MacBook Pro M3")))
                .andExpect(jsonPath("$.status", is("MAINTENANCE")));
    }

    @Test
    void testUpdateAsset_InvalidId_ReturnsNotFound() throws Exception {
        Asset asset = createAsset("LAP-001", "MacBook Pro");

        mockMvc.perform(put("/api/assets/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(asset)))
                .andExpect(status().isNotFound());
    }

    @Test
    void testDeleteAsset_ValidId_ReturnsNoContent() throws Exception {
        Asset asset = createAsset("LAP-001", "MacBook Pro");
        Asset saved = assetRepository.save(asset);

        mockMvc.perform(delete("/api/assets/" + saved.getId()))
                .andExpect(status().isNoContent());

        // Verify asset is deleted
        assert assetRepository.findById(saved.getId()).isEmpty();
    }

    @Test
    void testDeleteAsset_InvalidId_ReturnsNotFound() throws Exception {
        mockMvc.perform(delete("/api/assets/999"))
                .andExpect(status().isNotFound());
    }

    private Asset createAsset(String assetTag, String name) {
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
        return asset;
    }
}
