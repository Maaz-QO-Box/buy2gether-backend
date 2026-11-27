package com.buy2gether.repository;

import com.buy2gether.domain.Campaign;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Campaign entity.
 */
@Repository
public interface CampaignRepository extends JpaRepository<Campaign, Long>, JpaSpecificationExecutor<Campaign> {
    default Optional<Campaign> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<Campaign> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<Campaign> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select campaign from Campaign campaign left join fetch campaign.product left join fetch campaign.society",
        countQuery = "select count(campaign) from Campaign campaign"
    )
    Page<Campaign> findAllWithToOneRelationships(Pageable pageable);

    @Query("select campaign from Campaign campaign left join fetch campaign.product left join fetch campaign.society")
    List<Campaign> findAllWithToOneRelationships();

    @Query(
        "select campaign from Campaign campaign left join fetch campaign.product left join fetch campaign.society where campaign.id =:id"
    )
    Optional<Campaign> findOneWithToOneRelationships(@Param("id") Long id);
}
