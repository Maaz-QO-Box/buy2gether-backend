package com.buy2gether.repository;

import com.buy2gether.domain.OtpCode;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OtpCodeRepository extends JpaRepository<OtpCode, Long> {
    Optional<OtpCode> findFirstByTargetAndPurposeAndUsedFalseOrderByCreatedAtDesc(String target, String purpose);

    long countByTargetAndPurposeAndCreatedAtAfter(String target, String purpose, Instant after);
}