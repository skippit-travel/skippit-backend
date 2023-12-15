package com.tnt.skipper.service.area;

import com.tnt.skipper.model.area.Country;
import com.tnt.skipper.repository.area.CountryRepository;
import com.tnt.skipper.service.AbstractService;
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
	public static final String SPRING_KEY = "com.tnt.skipper.service.area.CountryService";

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
