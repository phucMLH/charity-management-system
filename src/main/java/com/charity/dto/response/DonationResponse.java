package com.charity.dto.response;

import com.charity.model.Donation;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DonationResponse {
    private Long id;
    private BigDecimal amount;
    private String message;
    private Boolean anonymous;
    private String paymentStatus;
    private String paymentMethod;
    private String donorName;
    private Long campaignId;
    private String campaignTitle;
    private LocalDateTime createdAt;

    public static DonationResponse fromEntity(Donation donation) {
        return DonationResponse.builder()
                .id(donation.getId())
                .amount(donation.getAmount())
                .message(donation.getMessage())
                .anonymous(donation.getAnonymous())
                .paymentStatus(donation.getPaymentStatus().name())
                .paymentMethod(donation.getPaymentMethod())
                .donorName(donation.getAnonymous() ? "Anonymous" : 
                          (donation.getDonor() != null ? donation.getDonor().getUsername() : "Guest"))
                .campaignId(donation.getCampaign().getId())
                .campaignTitle(donation.getCampaign().getTitle())
                .createdAt(donation.getCreatedAt())
                .build();
    }
}
