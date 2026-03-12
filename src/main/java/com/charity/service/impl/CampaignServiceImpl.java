package com.charity.service.impl;

import com.charity.dto.request.CampaignRequest;
import com.charity.dto.response.CampaignResponse;
import com.charity.exception.ResourceNotFoundException;
import com.charity.exception.UnauthorizedException;
import com.charity.model.Campaign;
import com.charity.model.User;
import com.charity.repository.CampaignRepository;
import com.charity.repository.UserRepository;
import com.charity.service.CampaignService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@Transactional
public class CampaignServiceImpl implements CampaignService {

    @Autowired
    private CampaignRepository campaignRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public CampaignResponse createCampaign(CampaignRequest request, String username) {
        User organizer = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Campaign campaign = Campaign.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .targetAmount(request.getTargetAmount())
                .currentAmount(BigDecimal.ZERO)
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .status(Campaign.CampaignStatus.PENDING)
                .imageUrl(request.getImageUrl())
                .organizer(organizer)
                .build();

        Campaign savedCampaign = campaignRepository.save(campaign);
        return CampaignResponse.fromEntity(savedCampaign);
    }

    @Override
    public CampaignResponse updateCampaign(Long id, CampaignRequest request, String username) {
        Campaign campaign = campaignRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Campaign not found"));

        if (!campaign.getOrganizer().getUsername().equals(username)) {
            throw new UnauthorizedException("You are not authorized to update this campaign");
        }

        campaign.setTitle(request.getTitle());
        campaign.setDescription(request.getDescription());
        campaign.setTargetAmount(request.getTargetAmount());
        campaign.setStartDate(request.getStartDate());
        campaign.setEndDate(request.getEndDate());
        campaign.setImageUrl(request.getImageUrl());

        Campaign updatedCampaign = campaignRepository.save(campaign);
        return CampaignResponse.fromEntity(updatedCampaign);
    }

    @Override
    @Transactional(readOnly = true)
    public CampaignResponse getCampaignById(Long id) {
        Campaign campaign = campaignRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Campaign not found"));
        return CampaignResponse.fromEntity(campaign);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CampaignResponse> getAllCampaigns(Pageable pageable) {
        return campaignRepository.findAll(pageable)
                .map(CampaignResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CampaignResponse> getCampaignsByStatus(String status, Pageable pageable) {
        Campaign.CampaignStatus campaignStatus = Campaign.CampaignStatus.valueOf(status.toUpperCase());
        return campaignRepository.findByStatus(campaignStatus, pageable)
                .map(CampaignResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CampaignResponse> getMyCampaigns(String username, Pageable pageable) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        return campaignRepository.findByOrganizerId(user.getId(), pageable)
                .map(CampaignResponse::fromEntity);
    }

    @Override
    public void deleteCampaign(Long id, String username) {
        Campaign campaign = campaignRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Campaign not found"));

        if (!campaign.getOrganizer().getUsername().equals(username)) {
            throw new UnauthorizedException("You are not authorized to delete this campaign");
        }

        campaignRepository.delete(campaign);
    }

    @Override
    public CampaignResponse updateCampaignStatus(Long id, String status, String username) {
        Campaign campaign = campaignRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Campaign not found"));

        if (!campaign.getOrganizer().getUsername().equals(username)) {
            throw new UnauthorizedException("You are not authorized to update this campaign");
        }

        Campaign.CampaignStatus campaignStatus = Campaign.CampaignStatus.valueOf(status.toUpperCase());
        campaign.setStatus(campaignStatus);

        Campaign updatedCampaign = campaignRepository.save(campaign);
        return CampaignResponse.fromEntity(updatedCampaign);
    }
}
