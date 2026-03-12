package com.charity.service;

import com.charity.dto.request.DonationRequest;
import com.charity.dto.response.DonationResponse;
import com.charity.exception.ResourceNotFoundException;
import com.charity.model.Campaign;
import com.charity.model.Donation;
import com.charity.model.User;
import com.charity.repository.CampaignRepository;
import com.charity.repository.DonationRepository;
import com.charity.repository.UserRepository;
import com.charity.service.impl.DonationServiceImpl;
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
class DonationServiceTest {

    @Mock
    private DonationRepository donationRepository;

    @Mock
    private CampaignRepository campaignRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private DonationServiceImpl donationService;

    private User testUser;
    private Campaign testCampaign;
    private Donation testDonation;
    private DonationRequest donationRequest;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .username("donor")
                .email("donor@test.com")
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

        testDonation = Donation.builder()
                .amount(new BigDecimal("100"))
                .message("Good luck!")
                .anonymous(false)
                .paymentStatus(Donation.PaymentStatus.COMPLETED)
                .paymentMethod("Credit Card")
                .donor(testUser)
                .campaign(testCampaign)
                .build();
        testDonation.setId(1L);

        donationRequest = new DonationRequest();
        donationRequest.setAmount(new BigDecimal("100"));
        donationRequest.setMessage("Good luck!");
        donationRequest.setAnonymous(false);
        donationRequest.setPaymentMethod("Credit Card");
    }

    @Test
    void createDonation_Success() {
        when(campaignRepository.findById(1L)).thenReturn(Optional.of(testCampaign));
        when(userRepository.findByUsername("donor")).thenReturn(Optional.of(testUser));
        when(donationRepository.save(any(Donation.class))).thenReturn(testDonation);
        when(campaignRepository.save(any(Campaign.class))).thenReturn(testCampaign);

        DonationResponse response = donationService.createDonation(1L, donationRequest, "donor");

        assertNotNull(response);
        assertEquals(new BigDecimal("100"), response.getAmount());
        assertEquals("Good luck!", response.getMessage());
        verify(donationRepository, times(1)).save(any(Donation.class));
        verify(campaignRepository, times(1)).save(any(Campaign.class));
    }

    @Test
    void createDonation_CampaignNotFound() {
        when(campaignRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            donationService.createDonation(1L, donationRequest, "donor");
        });
    }

    @Test
    void createDonation_Anonymous() {
        donationRequest.setAnonymous(true);
        testDonation.setAnonymous(true);
        testDonation.setDonor(null);

        when(campaignRepository.findById(1L)).thenReturn(Optional.of(testCampaign));
        when(donationRepository.save(any(Donation.class))).thenReturn(testDonation);
        when(campaignRepository.save(any(Campaign.class))).thenReturn(testCampaign);

        DonationResponse response = donationService.createDonation(1L, donationRequest, null);

        assertNotNull(response);
        assertTrue(response.getAnonymous());
        assertEquals("Anonymous", response.getDonorName());
    }

    @Test
    void getDonationById_Success() {
        when(donationRepository.findById(1L)).thenReturn(Optional.of(testDonation));

        DonationResponse response = donationService.getDonationById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals(new BigDecimal("100"), response.getAmount());
    }

    @Test
    void getDonationById_NotFound() {
        when(donationRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            donationService.getDonationById(1L);
        });
    }

    @Test
    void getDonationsByCampaign_Success() {
        List<Donation> donations = List.of(testDonation);
        Page<Donation> donationPage = new PageImpl<>(donations);
        Pageable pageable = PageRequest.of(0, 10);

        when(donationRepository.findByCampaignId(1L, pageable)).thenReturn(donationPage);

        Page<DonationResponse> response = donationService.getDonationsByCampaign(1L, pageable);

        assertNotNull(response);
        assertEquals(1, response.getTotalElements());
        assertEquals(new BigDecimal("100"), response.getContent().get(0).getAmount());
    }

    @Test
    void getMyDonations_Success() {
        List<Donation> donations = List.of(testDonation);
        Page<Donation> donationPage = new PageImpl<>(donations);
        Pageable pageable = PageRequest.of(0, 10);

        when(userRepository.findByUsername("donor")).thenReturn(Optional.of(testUser));
        when(donationRepository.findByDonorId(1L, pageable)).thenReturn(donationPage);

        Page<DonationResponse> response = donationService.getMyDonations("donor", pageable);

        assertNotNull(response);
        assertEquals(1, response.getTotalElements());
    }
}
