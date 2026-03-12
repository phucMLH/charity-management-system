package com.charity.service;

import com.charity.dto.request.DonationRequest;
import com.charity.dto.response.DonationResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface DonationService {
    DonationResponse createDonation(Long campaignId, DonationRequest request, String username);
    DonationResponse getDonationById(Long id);
    Page<DonationResponse> getDonationsByCampaign(Long campaignId, Pageable pageable);
    Page<DonationResponse> getMyDonations(String username, Pageable pageable);
}
