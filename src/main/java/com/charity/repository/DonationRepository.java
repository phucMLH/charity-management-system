package com.charity.repository;

import com.charity.model.Donation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
public interface DonationRepository extends JpaRepository<Donation, Long> {
    
    Page<Donation> findByCampaignId(Long campaignId, Pageable pageable);
    
    Page<Donation> findByDonorId(Long donorId, Pageable pageable);
    
    @Query("SELECT SUM(d.amount) FROM Donation d WHERE d.campaign.id = :campaignId AND d.paymentStatus = 'COMPLETED'")
    BigDecimal sumAmountByCampaignId(Long campaignId);
    
    @Query("SELECT COUNT(d) FROM Donation d WHERE d.campaign.id = :campaignId AND d.paymentStatus = 'COMPLETED'")
    Long countByCampaignId(Long campaignId);
}
