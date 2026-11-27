package com.buy2gether.repository;

import com.buy2gether.domain.CustomerOrder;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the CustomerOrder entity.
 */
@Repository
public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, Long>, JpaSpecificationExecutor<CustomerOrder> {
    @Query("select customerOrder from CustomerOrder customerOrder where customerOrder.user.login = ?#{authentication.name}")
    List<CustomerOrder> findByUserIsCurrentUser();

    default Optional<CustomerOrder> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<CustomerOrder> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<CustomerOrder> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select customerOrder from CustomerOrder customerOrder left join fetch customerOrder.user left join fetch customerOrder.society",
        countQuery = "select count(customerOrder) from CustomerOrder customerOrder"
    )
    Page<CustomerOrder> findAllWithToOneRelationships(Pageable pageable);

    @Query("select customerOrder from CustomerOrder customerOrder left join fetch customerOrder.user left join fetch customerOrder.society")
    List<CustomerOrder> findAllWithToOneRelationships();

    @Query(
        "select customerOrder from CustomerOrder customerOrder left join fetch customerOrder.user left join fetch customerOrder.society where customerOrder.id =:id"
    )
    Optional<CustomerOrder> findOneWithToOneRelationships(@Param("id") Long id);
}
