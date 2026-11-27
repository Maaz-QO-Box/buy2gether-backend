package com.buy2gether.repository;

import com.buy2gether.domain.CustomerOrder;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerOrderLookupRepository extends JpaRepository<CustomerOrder, Long> {
    List<CustomerOrder> findAllByUserIdOrderByPlacedAtDesc(Long userId);
    List<CustomerOrder> findAllBySocietyId(Long societyId);
}