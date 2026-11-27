package com.buy2gether.repository;

import com.buy2gether.domain.Announcement;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Announcement entity.
 */
@Repository
public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {
    @Query("select announcement from Announcement announcement where announcement.author.login = ?#{authentication.name}")
    List<Announcement> findByAuthorIsCurrentUser();

    default Optional<Announcement> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<Announcement> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<Announcement> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select announcement from Announcement announcement left join fetch announcement.society left join fetch announcement.author",
        countQuery = "select count(announcement) from Announcement announcement"
    )
    Page<Announcement> findAllWithToOneRelationships(Pageable pageable);

    @Query("select announcement from Announcement announcement left join fetch announcement.society left join fetch announcement.author")
    List<Announcement> findAllWithToOneRelationships();

    @Query(
        "select announcement from Announcement announcement left join fetch announcement.society left join fetch announcement.author where announcement.id =:id"
    )
    Optional<Announcement> findOneWithToOneRelationships(@Param("id") Long id);
}
