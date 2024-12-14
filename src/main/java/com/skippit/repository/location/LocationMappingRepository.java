package com.skippit.repository.location;

import com.skippit.model.location.LocationMapping;
import com.skippit.model.product.BookingManagerSource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LocationMappingRepository extends JpaRepository<LocationMapping, Long>, JpaSpecificationExecutor<LocationMapping> {
    List<LocationMapping> findAllBySource(BookingManagerSource source);
    Optional<LocationMapping> findBySourceAndLocationId(BookingManagerSource source, Long locationId);
    void deleteByLocationId(Long locationId);
}
