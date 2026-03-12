package com.charity.repository;

import com.charity.model.Campaign;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CampaignRepository extends JpaRepository<Campaign, Long> {
    
    Page<Campaign> findByStatus(Campaign.CampaignStatus status, Pageable pageable);
    
    @Query("SELECT c FROM Campaign c WHERE c.organizer.id = :organizerId")
    Page<Campaign> findByOrganizerId(Long organizerId, Pageable pageable);
    
    @Query("SELECT c FROM Campaign c WHERE c.status = :status ORDER BY c.createdAt DESC")
    List<Campaign> findRecentCampaignsByStatus(Campaign.CampaignStatus status);
}
