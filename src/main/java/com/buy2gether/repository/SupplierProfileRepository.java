package com.buy2gether.repository;

import com.buy2gether.domain.SupplierProfile;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the SupplierProfile entity.
 */
@Repository
public interface SupplierProfileRepository extends JpaRepository<SupplierProfile, Long> {
    default Optional<SupplierProfile> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<SupplierProfile> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<SupplierProfile> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select supplierProfile from SupplierProfile supplierProfile left join fetch supplierProfile.user",
        countQuery = "select count(supplierProfile) from SupplierProfile supplierProfile"
    )
    Page<SupplierProfile> findAllWithToOneRelationships(Pageable pageable);

    @Query("select supplierProfile from SupplierProfile supplierProfile left join fetch supplierProfile.user")
    List<SupplierProfile> findAllWithToOneRelationships();

    @Query("select supplierProfile from SupplierProfile supplierProfile left join fetch supplierProfile.user where supplierProfile.id =:id")
    Optional<SupplierProfile> findOneWithToOneRelationships(@Param("id") Long id);
}
