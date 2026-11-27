package com.buy2gether.repository;

import com.buy2gether.domain.OrderLine;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderLineLookupRepository extends JpaRepository<OrderLine, Long> {
    boolean existsByOrderUserIdAndProductId(Long userId, Long productId);

    List<OrderLine> findAllByOrderId(Long orderId);
}