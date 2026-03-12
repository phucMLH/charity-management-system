package com.charity.controller;

import com.charity.dto.request.CampaignRequest;
import com.charity.dto.response.CampaignResponse;
import com.charity.service.CampaignService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/campaigns")
@Tag(name = "Campaigns", description = "Campaign management APIs")
@CrossOrigin(origins = "*", maxAge = 3600)
public class CampaignController {

    @Autowired
    private CampaignService campaignService;

    @PostMapping
    @PreAuthorize("hasRole('ORGANIZER') or hasRole('ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Create new campaign", description = "Create a new charity campaign (Organizer/Admin only)")
    public ResponseEntity<CampaignResponse> createCampaign(
            @Valid @RequestBody CampaignRequest request,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(campaignService.createCampaign(request, authentication.getName()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ORGANIZER') or hasRole('ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Update campaign", description = "Update campaign details (Owner/Admin only)")
    public ResponseEntity<CampaignResponse> updateCampaign(
            @PathVariable Long id,
            @Valid @RequestBody CampaignRequest request,
            Authentication authentication) {
        return ResponseEntity.ok(campaignService.updateCampaign(id, request, authentication.getName()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get campaign by ID", description = "Get detailed information about a specific campaign")
    public ResponseEntity<CampaignResponse> getCampaignById(@PathVariable Long id) {
        return ResponseEntity.ok(campaignService.getCampaignById(id));
    }

    @GetMapping
    @Operation(summary = "Get all campaigns", description = "Get paginated list of all campaigns")
    public ResponseEntity<Page<CampaignResponse>> getAllCampaigns(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("ASC") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return ResponseEntity.ok(campaignService.getAllCampaigns(pageable));
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Get campaigns by status", description = "Get campaigns filtered by status (PENDING, ACTIVE, COMPLETED, CANCELLED)")
    public ResponseEntity<Page<CampaignResponse>> getCampaignsByStatus(
            @PathVariable String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return ResponseEntity.ok(campaignService.getCampaignsByStatus(status, pageable));
    }

    @GetMapping("/my-campaigns")
    @PreAuthorize("hasRole('ORGANIZER') or hasRole('ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Get my campaigns", description = "Get campaigns created by current user")
    public ResponseEntity<Page<CampaignResponse>> getMyCampaigns(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return ResponseEntity.ok(campaignService.getMyCampaigns(authentication.getName(), pageable));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ORGANIZER') or hasRole('ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Update campaign status", description = "Update campaign status (Owner/Admin only)")
    public ResponseEntity<CampaignResponse> updateCampaignStatus(
            @PathVariable Long id,
            @RequestParam String status,
            Authentication authentication) {
        return ResponseEntity.ok(campaignService.updateCampaignStatus(id, status, authentication.getName()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ORGANIZER') or hasRole('ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Delete campaign", description = "Delete a campaign (Owner/Admin only)")
    public ResponseEntity<Void> deleteCampaign(
            @PathVariable Long id,
            Authentication authentication) {
        campaignService.deleteCampaign(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}
