package com.skippit.repository.location;

import com.skippit.model.location.RegionMapping;
import com.skippit.model.product.BookingManagerSource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RegionMappingRepository extends JpaRepository<RegionMapping, Long>, JpaSpecificationExecutor<RegionMapping> {
    List<RegionMapping> findAllBySource(BookingManagerSource source);
}
