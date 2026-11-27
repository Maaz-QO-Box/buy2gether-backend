package com.buy2gether.repository;

import com.buy2gether.domain.PriceTier;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the PriceTier entity.
 */
@Repository
public interface PriceTierRepository extends JpaRepository<PriceTier, Long> {
    default Optional<PriceTier> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<PriceTier> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<PriceTier> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select priceTier from PriceTier priceTier left join fetch priceTier.product",
        countQuery = "select count(priceTier) from PriceTier priceTier"
    )
    Page<PriceTier> findAllWithToOneRelationships(Pageable pageable);

    @Query("select priceTier from PriceTier priceTier left join fetch priceTier.product")
    List<PriceTier> findAllWithToOneRelationships();

    @Query("select priceTier from PriceTier priceTier left join fetch priceTier.product where priceTier.id =:id")
    Optional<PriceTier> findOneWithToOneRelationships(@Param("id") Long id);
}
