package com.buy2gether.repository;

import com.buy2gether.domain.RecurringOrder;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the RecurringOrder entity.
 */
@Repository
public interface RecurringOrderRepository extends JpaRepository<RecurringOrder, Long> {
    @Query("select recurringOrder from RecurringOrder recurringOrder where recurringOrder.user.login = ?#{authentication.name}")
    List<RecurringOrder> findByUserIsCurrentUser();

    default Optional<RecurringOrder> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<RecurringOrder> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<RecurringOrder> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select recurringOrder from RecurringOrder recurringOrder left join fetch recurringOrder.user left join fetch recurringOrder.product",
        countQuery = "select count(recurringOrder) from RecurringOrder recurringOrder"
    )
    Page<RecurringOrder> findAllWithToOneRelationships(Pageable pageable);

    @Query(
        "select recurringOrder from RecurringOrder recurringOrder left join fetch recurringOrder.user left join fetch recurringOrder.product"
    )
    List<RecurringOrder> findAllWithToOneRelationships();

    @Query(
        "select recurringOrder from RecurringOrder recurringOrder left join fetch recurringOrder.user left join fetch recurringOrder.product where recurringOrder.id =:id"
    )
    Optional<RecurringOrder> findOneWithToOneRelationships(@Param("id") Long id);
}
