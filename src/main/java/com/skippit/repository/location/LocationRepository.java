package com.skippit.repository.location;

import com.skippit.model.base.Status;
import com.skippit.model.location.Location;
import com.skippit.repository.AbstractRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LocationRepository extends AbstractRepository<Location> {
    boolean existsByRegionId(Long regionId);
    Optional<Location> findOneByCode(String code);

    @Query(
        "SELECT l FROM Location l " +
        "WHERE l.status = :status " +
        "AND l.region.status = :status " +
        "AND l.region.country.status = :status"
    )
    List<Location> findAllByStatus(@Param("status") Status status);
}
