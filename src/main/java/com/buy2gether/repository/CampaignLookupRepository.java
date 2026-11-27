package com.buy2gether.repository;

import com.buy2gether.domain.Campaign;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CampaignLookupRepository extends JpaRepository<Campaign, Long> {
    Optional<Campaign> findOneByProductIdAndSocietyId(Long productId, Long societyId);

    List<Campaign> findAllBySocietyId(Long societyId);
}