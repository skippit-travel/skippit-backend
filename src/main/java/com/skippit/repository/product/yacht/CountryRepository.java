package com.skippit.repository.product.yacht;

import com.skippit.model.product.yacht.Country;
import com.skippit.repository.AbstractRepository;
import org.springframework.stereotype.Repository;

@Repository(value = "com.skippit.repository.product.yacht.CountryRepository")
public interface CountryRepository extends AbstractRepository<Country> {
}
