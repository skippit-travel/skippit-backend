package com.skippit.yacht;

import com.skippit.common.AbstractRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VesselRepository extends AbstractRepository<Vessel> {
    @Query(value = "select id from skp_vessel where id = :id for no key update", nativeQuery = true)
    Optional<Long> lockById(Long id);

    @Query("select count(v) > 0 from Vessel v where lower(v.name) = lower(:name) and v.model = :model and v.status = com.skippit.common.Status.ACTIVE")
    boolean existsByNameAndModel(String name, YachtModel model);
}
