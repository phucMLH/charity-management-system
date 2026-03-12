package com.charity.controller;

import com.charity.dto.request.CampaignRequest;
import com.charity.dto.response.CampaignResponse;
import com.charity.service.CampaignService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CampaignController.class)
@AutoConfigureMockMvc
class CampaignControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CampaignService campaignService;

    private CampaignRequest campaignRequest;
    private CampaignResponse campaignResponse;

    @BeforeEach
    void setUp() {
        campaignRequest = new CampaignRequest();
        campaignRequest.setTitle("Help Children in Need");
        campaignRequest.setDescription("Support education for children");
        campaignRequest.setTargetAmount(new BigDecimal("10000"));
        campaignRequest.setStartDate(LocalDate.now());
        campaignRequest.setEndDate(LocalDate.now().plusMonths(1));

        campaignResponse = CampaignResponse.builder()
                .id(1L)
                .title("Help Children in Need")
                .description("Support education for children")
                .targetAmount(new BigDecimal("10000"))
                .currentAmount(BigDecimal.ZERO)
                .startDate(LocalDate.now())
                .endDate(LocalDate.now().plusMonths(1))
                .status("ACTIVE")
                .organizerName("organizer")
                .organizerId(1L)
                .totalDonations(0)
                .build();
    }

    @Test
    @WithMockUser(username = "organizer", roles = {"ORGANIZER"})
    void createCampaign_Success() throws Exception {
        when(campaignService.createCampaign(any(CampaignRequest.class), eq("organizer")))
                .thenReturn(campaignResponse);

        mockMvc.perform(post("/api/campaigns")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(campaignRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Help Children in Need"))
                .andExpect(jsonPath("$.targetAmount").value(10000));
    }

    @Test
    void getCampaignById_Success() throws Exception {
        when(campaignService.getCampaignById(1L)).thenReturn(campaignResponse);

        mockMvc.perform(get("/api/campaigns/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Help Children in Need"));
    }

    @Test
    void getAllCampaigns_Success() throws Exception {
        Page<CampaignResponse> campaignPage = new PageImpl<>(List.of(campaignResponse));
        when(campaignService.getAllCampaigns(any())).thenReturn(campaignPage);

        mockMvc.perform(get("/api/campaigns")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Help Children in Need"));
    }
}
