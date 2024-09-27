package com.skippit.nausys.repository;

import com.skippit.nausys.model.NssCountry;
import com.skippit.repository.AbstractRepository;
import org.springframework.stereotype.Repository;

@Repository(value = "com.skippit.nausys.repository.CountryRepository")
public interface NssCountryRepository extends AbstractRepository<NssCountry> {
}
