package com.charity.service;

import com.charity.dto.request.CampaignRequest;
import com.charity.dto.response.CampaignResponse;
import com.charity.exception.ResourceNotFoundException;
import com.charity.exception.UnauthorizedException;
import com.charity.model.Campaign;
import com.charity.model.User;
import com.charity.repository.CampaignRepository;
import com.charity.repository.UserRepository;
import com.charity.service.impl.CampaignServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CampaignServiceTest {

    @Mock
    private CampaignRepository campaignRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CampaignServiceImpl campaignService;

    private User testUser;
    private Campaign testCampaign;
    private CampaignRequest campaignRequest;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .username("organizer")
                .email("organizer@test.com")
                .password("password")
                .active(true)
                .build();
        testUser.setId(1L);

        testCampaign = Campaign.builder()
                .title("Help Children in Need")
                .description("Support education for children")
                .targetAmount(new BigDecimal("10000"))
                .currentAmount(BigDecimal.ZERO)
                .startDate(LocalDate.now())
                .endDate(LocalDate.now().plusMonths(1))
                .status(Campaign.CampaignStatus.ACTIVE)
                .organizer(testUser)
                .donations(new ArrayList<>())
                .build();
        testCampaign.setId(1L);

        campaignRequest = new CampaignRequest();
        campaignRequest.setTitle("Help Children in Need");
        campaignRequest.setDescription("Support education for children");
        campaignRequest.setTargetAmount(new BigDecimal("10000"));
        campaignRequest.setStartDate(LocalDate.now());
        campaignRequest.setEndDate(LocalDate.now().plusMonths(1));
    }

    @Test
    void createCampaign_Success() {
        when(userRepository.findByUsername("organizer")).thenReturn(Optional.of(testUser));
        when(campaignRepository.save(any(Campaign.class))).thenReturn(testCampaign);

        CampaignResponse response = campaignService.createCampaign(campaignRequest, "organizer");

        assertNotNull(response);
        assertEquals("Help Children in Need", response.getTitle());
        assertEquals(new BigDecimal("10000"), response.getTargetAmount());
        verify(campaignRepository, times(1)).save(any(Campaign.class));
    }

    @Test
    void createCampaign_UserNotFound() {
        when(userRepository.findByUsername("organizer")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            campaignService.createCampaign(campaignRequest, "organizer");
        });
    }

    @Test
    void getCampaignById_Success() {
        when(campaignRepository.findById(1L)).thenReturn(Optional.of(testCampaign));

        CampaignResponse response = campaignService.getCampaignById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Help Children in Need", response.getTitle());
    }

    @Test
    void getCampaignById_NotFound() {
        when(campaignRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            campaignService.getCampaignById(1L);
        });
    }

    @Test
    void getAllCampaigns_Success() {
        List<Campaign> campaigns = List.of(testCampaign);
        Page<Campaign> campaignPage = new PageImpl<>(campaigns);
        Pageable pageable = PageRequest.of(0, 10);

        when(campaignRepository.findAll(pageable)).thenReturn(campaignPage);

        Page<CampaignResponse> response = campaignService.getAllCampaigns(pageable);

        assertNotNull(response);
        assertEquals(1, response.getTotalElements());
        assertEquals("Help Children in Need", response.getContent().get(0).getTitle());
    }

    @Test
    void updateCampaign_Success() {
        when(campaignRepository.findById(1L)).thenReturn(Optional.of(testCampaign));
        when(campaignRepository.save(any(Campaign.class))).thenReturn(testCampaign);

        CampaignRequest updateRequest = new CampaignRequest();
        updateRequest.setTitle("Updated Title");
        updateRequest.setDescription("Updated Description");
        updateRequest.setTargetAmount(new BigDecimal("15000"));
        updateRequest.setStartDate(LocalDate.now());
        updateRequest.setEndDate(LocalDate.now().plusMonths(2));

        CampaignResponse response = campaignService.updateCampaign(1L, updateRequest, "organizer");

        assertNotNull(response);
        verify(campaignRepository, times(1)).save(any(Campaign.class));
    }

    @Test
    void updateCampaign_Unauthorized() {
        when(campaignRepository.findById(1L)).thenReturn(Optional.of(testCampaign));

        assertThrows(UnauthorizedException.class, () -> {
            campaignService.updateCampaign(1L, campaignRequest, "otheruser");
        });
    }

    @Test
    void deleteCampaign_Success() {
        when(campaignRepository.findById(1L)).thenReturn(Optional.of(testCampaign));
        doNothing().when(campaignRepository).delete(testCampaign);

        campaignService.deleteCampaign(1L, "organizer");

        verify(campaignRepository, times(1)).delete(testCampaign);
    }

    @Test
    void deleteCampaign_Unauthorized() {
        when(campaignRepository.findById(1L)).thenReturn(Optional.of(testCampaign));

        assertThrows(UnauthorizedException.class, () -> {
            campaignService.deleteCampaign(1L, "otheruser");
        });
    }
}
