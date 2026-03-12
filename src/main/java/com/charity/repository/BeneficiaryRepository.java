package com.charity.repository;

import com.charity.model.Beneficiary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BeneficiaryRepository extends JpaRepository<Beneficiary, Long> {
    
    Page<Beneficiary> findByCampaignId(Long campaignId, Pageable pageable);
    
    Page<Beneficiary> findByStatus(Beneficiary.BeneficiaryStatus status, Pageable pageable);
}
