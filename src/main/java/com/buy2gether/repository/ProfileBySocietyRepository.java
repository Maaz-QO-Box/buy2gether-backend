package com.buy2gether.repository;

import com.buy2gether.domain.UserProfile;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProfileBySocietyRepository extends JpaRepository<UserProfile, Long> {
    List<UserProfile> findAllBySocietyId(Long societyId);
}