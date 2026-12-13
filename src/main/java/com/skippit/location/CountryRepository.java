package com.skippit.location;

import com.skippit.common.AbstractRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CountryRepository extends AbstractRepository<Country> {
    boolean existsByIsoAndIdNot(String iso, Long id);
    boolean existsByIso(String iso);
    Optional<Country> findByIso(String iso);
}
