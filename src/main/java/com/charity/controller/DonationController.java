package com.charity.controller;

import com.charity.dto.request.DonationRequest;
import com.charity.dto.response.DonationResponse;
import com.charity.service.DonationService;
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
@RequestMapping("/donations")
@Tag(name = "Donations", description = "Donation management APIs")
@CrossOrigin(origins = "*", maxAge = 3600)
public class DonationController {

    @Autowired
    private DonationService donationService;

    @PostMapping("/campaigns/{campaignId}")
    @Operation(summary = "Create donation", description = "Make a donation to a campaign")
    public ResponseEntity<DonationResponse> createDonation(
            @PathVariable Long campaignId,
            @Valid @RequestBody DonationRequest request,
            Authentication authentication) {
        String username = authentication != null ? authentication.getName() : null;
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(donationService.createDonation(campaignId, request, username));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get donation by ID", description = "Get detailed information about a specific donation")
    public ResponseEntity<DonationResponse> getDonationById(@PathVariable Long id) {
        return ResponseEntity.ok(donationService.getDonationById(id));
    }

    @GetMapping("/campaigns/{campaignId}")
    @Operation(summary = "Get donations by campaign", description = "Get paginated list of donations for a specific campaign")
    public ResponseEntity<Page<DonationResponse>> getDonationsByCampaign(
            @PathVariable Long campaignId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return ResponseEntity.ok(donationService.getDonationsByCampaign(campaignId, pageable));
    }

    @GetMapping("/my-donations")
    @PreAuthorize("isAuthenticated()")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Get my donations", description = "Get donations made by current user")
    public ResponseEntity<Page<DonationResponse>> getMyDonations(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return ResponseEntity.ok(donationService.getMyDonations(authentication.getName(), pageable));
    }
}
