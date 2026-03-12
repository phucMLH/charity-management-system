package com.charity.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Entity
@Table(name = "beneficiaries")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Beneficiary extends BaseEntity {

    @NotBlank
    @Size(max = 100)
    @Column(nullable = false)
    private String fullName;

    @Size(max = 20)
    private String phoneNumber;

    @Size(max = 200)
    private String address;

    @Column(columnDefinition = "TEXT")
    private String story;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    @Builder.Default
    private BeneficiaryStatus status = BeneficiaryStatus.PENDING;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campaign_id", nullable = false)
    private Campaign campaign;

    public enum BeneficiaryStatus {
        PENDING,
        APPROVED,
        RECEIVING_AID,
        COMPLETED
    }
}
