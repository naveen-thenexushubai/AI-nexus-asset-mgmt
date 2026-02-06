package com.company.asset.controller;

import com.company.asset.model.Asset;
import com.company.asset.service.AssetService;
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

@RestController
@RequestMapping("/api/assets")
@Tag(name = "3. Asset Management", description = """
    APIs for managing company assets (laptops, monitors, phones, etc.).
    
    **Access Control:**
    - GET operations: Available to all authenticated users (ADMIN and USER)
    - POST/PUT/DELETE operations: Restricted to ADMIN role only
    
    **Note:** You must be logged in and provide a valid JWT token to access these endpoints.
    """)
public class AssetController {

    @Autowired
    private AssetService assetService;

    @Operation(
        summary = "Get all assets",
        description = """
            Retrieve a list of all assets in the system.
            
            **Access:** ADMIN and USER roles
            **Authentication:** Required (JWT token)
            """
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved list of assets",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = Asset.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized - Invalid or missing JWT token", content = @Content),
        @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    @GetMapping
    public ResponseEntity<List<Asset>> getAllAssets() {
        try {
            List<Asset> assets = assetService.getAllAssets();
            return ResponseEntity.ok(assets);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Operation(
        summary = "Get asset by ID",
        description = """
            Retrieve a specific asset by its ID.
            
            **Access:** ADMIN and USER roles
            **Authentication:** Required (JWT token)
            """
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved asset",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = Asset.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized - Invalid or missing JWT token", content = @Content),
        @ApiResponse(responseCode = "404", description = "Asset not found", content = @Content),
        @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<Asset> getAssetById(
        @Parameter(description = "ID of the asset to retrieve", required = true) @PathVariable Long id) {
        try {
            Asset asset = assetService.getAssetById(id);
            return ResponseEntity.ok(asset);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Operation(
        summary = "Create new asset",
        description = """
            Create a new asset with the provided information.
            
            **Access:** ADMIN role ONLY
            **Authentication:** Required (JWT token with ADMIN role)
            
            **Note:** USER role will receive 403 Forbidden error.
            """
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Asset created successfully",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = Asset.class))),
        @ApiResponse(responseCode = "400", description = "Invalid input or duplicate asset tag", content = @Content),
        @ApiResponse(responseCode = "401", description = "Unauthorized - Invalid or missing JWT token", content = @Content),
        @ApiResponse(responseCode = "403", description = "Forbidden - ADMIN role required", content = @Content),
        @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    @PostMapping
    public ResponseEntity<?> createAsset(
        @Parameter(description = "Asset object to create", required = true) @RequestBody Asset asset) {
        try {
            Asset createdAsset = assetService.createAsset(asset);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdAsset);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Operation(
        summary = "Update asset",
        description = """
            Update an existing asset's information.
            
            **Access:** ADMIN role ONLY
            **Authentication:** Required (JWT token with ADMIN role)
            
            **Note:** USER role will receive 403 Forbidden error.
            """
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Asset updated successfully",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = Asset.class))),
        @ApiResponse(responseCode = "400", description = "Invalid input", content = @Content),
        @ApiResponse(responseCode = "401", description = "Unauthorized - Invalid or missing JWT token", content = @Content),
        @ApiResponse(responseCode = "403", description = "Forbidden - ADMIN role required", content = @Content),
        @ApiResponse(responseCode = "404", description = "Asset not found", content = @Content),
        @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<?> updateAsset(
        @Parameter(description = "ID of the asset to update", required = true) @PathVariable Long id,
        @Parameter(description = "Updated asset object", required = true) @RequestBody Asset asset) {
        try {
            Asset updatedAsset = assetService.updateAsset(id, asset);
            return ResponseEntity.ok(updatedAsset);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Operation(
        summary = "Delete asset",
        description = """
            Delete an asset from the system.
            
            **Access:** ADMIN role ONLY
            **Authentication:** Required (JWT token with ADMIN role)
            
            **Note:** USER role will receive 403 Forbidden error.
            """
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Asset deleted successfully", content = @Content),
        @ApiResponse(responseCode = "401", description = "Unauthorized - Invalid or missing JWT token", content = @Content),
        @ApiResponse(responseCode = "403", description = "Forbidden - ADMIN role required", content = @Content),
        @ApiResponse(responseCode = "404", description = "Asset not found", content = @Content),
        @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteAsset(
        @Parameter(description = "ID of the asset to delete", required = true) @PathVariable Long id) {
        try {
            assetService.deleteAsset(id);
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
