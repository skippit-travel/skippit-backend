package com.skippit.service.location;

import com.skippit.model.location.Country;
import com.skippit.repository.location.CountryRepository;
import com.skippit.service.AbstractService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 *
 * @author TnT
 *
 */
@Service(CountryService.SPRING_KEY)
public class CountryService extends AbstractService<Country, CountryRepository> {
	public static final String SPRING_KEY = "com.skippit.service.location.CountryService";

	private Logger logger = LoggerFactory.getLogger(this.getClass());

	/**
	 * Constructor
	 *
	 * @param repo CountryRepository
	 */
	@Autowired
	public CountryService(CountryRepository repo) {
		super(repo);
	}
}
