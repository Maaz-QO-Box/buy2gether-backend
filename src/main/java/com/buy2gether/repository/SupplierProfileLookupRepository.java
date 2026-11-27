package com.buy2gether.repository;

import com.buy2gether.domain.SupplierProfile;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SupplierProfileLookupRepository extends JpaRepository<SupplierProfile, Long> {
    Optional<SupplierProfile> findOneByUserId(Long userId);
}