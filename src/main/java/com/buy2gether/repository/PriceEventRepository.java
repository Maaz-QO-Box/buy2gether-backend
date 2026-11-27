package com.buy2gether.repository;

import com.buy2gether.domain.PriceEvent;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the PriceEvent entity.
 */
@Repository
public interface PriceEventRepository extends JpaRepository<PriceEvent, Long> {
    default Optional<PriceEvent> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<PriceEvent> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<PriceEvent> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select priceEvent from PriceEvent priceEvent left join fetch priceEvent.product",
        countQuery = "select count(priceEvent) from PriceEvent priceEvent"
    )
    Page<PriceEvent> findAllWithToOneRelationships(Pageable pageable);

    @Query("select priceEvent from PriceEvent priceEvent left join fetch priceEvent.product")
    List<PriceEvent> findAllWithToOneRelationships();

    @Query("select priceEvent from PriceEvent priceEvent left join fetch priceEvent.product where priceEvent.id =:id")
    Optional<PriceEvent> findOneWithToOneRelationships(@Param("id") Long id);
}
