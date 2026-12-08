package com.skippit.service.location;

import com.skippit.model.location.Country;
import com.skippit.repository.location.CountryRepository;
import com.skippit.service.AbstractService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class CountryService extends AbstractService<Country, CountryRepository> {
    private Logger logger = LoggerFactory.getLogger(this.getClass());

    public CountryService(CountryRepository repo) {
        super(repo);
    }
}
