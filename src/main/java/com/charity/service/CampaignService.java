package com.charity.service;

import com.charity.dto.request.CampaignRequest;
import com.charity.dto.response.CampaignResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CampaignService {
    CampaignResponse createCampaign(CampaignRequest request, String username);
    CampaignResponse updateCampaign(Long id, CampaignRequest request, String username);
    CampaignResponse getCampaignById(Long id);
    Page<CampaignResponse> getAllCampaigns(Pageable pageable);
    Page<CampaignResponse> getCampaignsByStatus(String status, Pageable pageable);
    Page<CampaignResponse> getMyCampaigns(String username, Pageable pageable);
    void deleteCampaign(Long id, String username);
    CampaignResponse updateCampaignStatus(Long id, String status, String username);
}
