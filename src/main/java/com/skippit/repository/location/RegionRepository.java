package com.skippit.repository.location;

import com.skippit.model.base.Status;
import com.skippit.model.location.Region;
import com.skippit.repository.AbstractRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RegionRepository extends AbstractRepository<Region> {
    boolean existsByCountryId(Long countryId);

    @Query(
            "SELECT r FROM Region r " +
                    "WHERE r.status = :status " +
                    "AND r.country.status = :status"
    )
    List<Region> findAllByStatus(@Param("status") Status status);
}
