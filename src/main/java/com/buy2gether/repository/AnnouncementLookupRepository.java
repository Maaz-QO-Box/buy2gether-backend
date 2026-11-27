package com.buy2gether.repository;

import com.buy2gether.domain.Announcement;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AnnouncementLookupRepository extends JpaRepository<Announcement, Long> {
    List<Announcement> findAllBySocietyIdOrderByCreatedAtDesc(Long societyId);
}