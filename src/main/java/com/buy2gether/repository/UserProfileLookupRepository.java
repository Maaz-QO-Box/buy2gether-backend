package com.buy2gether.repository;

import com.buy2gether.domain.UserProfile;
import com.buy2gether.domain.enumeration.AccountType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserProfileLookupRepository extends JpaRepository<UserProfile, Long> {
    Optional<UserProfile> findOneByUserId(Long userId);
    boolean existsBySocietyIdAndAccountType(Long societyId, AccountType accountType);
}