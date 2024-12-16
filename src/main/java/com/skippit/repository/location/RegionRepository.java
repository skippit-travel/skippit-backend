package com.skippit.repository.location;

import com.skippit.model.location.Region;
import com.skippit.repository.AbstractRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RegionRepository extends AbstractRepository<Region> {
    boolean existsByCountryId(Long countryId);
}
