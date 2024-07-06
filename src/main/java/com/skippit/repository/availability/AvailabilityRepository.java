package com.skippit.repository.availability;

import com.skippit.model.availability.Availability;
import com.skippit.repository.AbstractRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 *
 * @author TnT
 *
 */
@Repository
public interface AvailabilityRepository extends AbstractRepository<Availability> {
    Optional<Availability> findByCrewId(Long crewId);
}