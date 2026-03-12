package com.charity.service.impl;

import com.charity.dto.request.DonationRequest;
import com.charity.dto.response.DonationResponse;
import com.charity.exception.ResourceNotFoundException;
import com.charity.model.Campaign;
import com.charity.model.Donation;
import com.charity.model.User;
import com.charity.repository.CampaignRepository;
import com.charity.repository.DonationRepository;
import com.charity.repository.UserRepository;
import com.charity.service.DonationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class DonationServiceImpl implements DonationService {

    @Autowired
    private DonationRepository donationRepository;

    @Autowired
    private CampaignRepository campaignRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public DonationResponse createDonation(Long campaignId, DonationRequest request, String username) {
        Campaign campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new ResourceNotFoundException("Campaign not found"));

        User donor = null;
        if (username != null && !request.getAnonymous()) {
            donor = userRepository.findByUsername(username).orElse(null);
        }

        Donation donation = Donation.builder()
                .amount(request.getAmount())
                .message(request.getMessage())
                .anonymous(request.getAnonymous())
                .paymentStatus(Donation.PaymentStatus.COMPLETED) // Simplified for demo
                .paymentMethod(request.getPaymentMethod())
                .transactionId(UUID.randomUUID().toString())
                .donor(donor)
                .campaign(campaign)
                .build();

        // Update campaign current amount
        campaign.addDonation(request.getAmount());
        campaignRepository.save(campaign);

        Donation savedDonation = donationRepository.save(donation);
        return DonationResponse.fromEntity(savedDonation);
    }

    @Override
    @Transactional(readOnly = true)
    public DonationResponse getDonationById(Long id) {
        Donation donation = donationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Donation not found"));
        return DonationResponse.fromEntity(donation);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DonationResponse> getDonationsByCampaign(Long campaignId, Pageable pageable) {
        return donationRepository.findByCampaignId(campaignId, pageable)
                .map(DonationResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DonationResponse> getMyDonations(String username, Pageable pageable) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        return donationRepository.findByDonorId(user.getId(), pageable)
                .map(DonationResponse::fromEntity);
    }
}
