package com.buy2gether.repository;

import com.buy2gether.domain.PricePlan;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the PricePlan entity.
 */
@Repository
public interface PricePlanRepository extends JpaRepository<PricePlan, Long> {
    @Query("select pricePlan from PricePlan pricePlan where pricePlan.user.login = ?#{authentication.name}")
    List<PricePlan> findByUserIsCurrentUser();

    default Optional<PricePlan> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<PricePlan> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<PricePlan> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select pricePlan from PricePlan pricePlan left join fetch pricePlan.user left join fetch pricePlan.product",
        countQuery = "select count(pricePlan) from PricePlan pricePlan"
    )
    Page<PricePlan> findAllWithToOneRelationships(Pageable pageable);

    @Query("select pricePlan from PricePlan pricePlan left join fetch pricePlan.user left join fetch pricePlan.product")
    List<PricePlan> findAllWithToOneRelationships();

    @Query(
        "select pricePlan from PricePlan pricePlan left join fetch pricePlan.user left join fetch pricePlan.product where pricePlan.id =:id"
    )
    Optional<PricePlan> findOneWithToOneRelationships(@Param("id") Long id);
}
