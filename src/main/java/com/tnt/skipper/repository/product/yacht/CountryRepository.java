package com.tnt.skipper.repository.product.yacht;

import com.tnt.skipper.model.product.yacht.Country;
import com.tnt.skipper.repository.AbstractRepository;
import org.springframework.stereotype.Repository;

@Repository(value = "com.tnt.skipper.repository.product.yacht.CountryRepository")
public interface CountryRepository extends AbstractRepository<Country> {
}
