package com.skippit.location;

import com.skippit.product.BookingManagerSource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LocationMappingRepository extends JpaRepository<LocationMapping, Long>, JpaSpecificationExecutor<LocationMapping> {
    Optional<LocationMapping> findBySourceAndLocationId(BookingManagerSource source, Long locationId);
    void deleteByLocationId(Long locationId);
}
