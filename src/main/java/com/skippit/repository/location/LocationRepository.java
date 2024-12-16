package com.skippit.repository.location;

import com.skippit.model.location.Location;
import com.skippit.repository.AbstractRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LocationRepository extends AbstractRepository<Location> {
    boolean existsByRegionId(Long regionId);
}
