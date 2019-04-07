package com.tnt.skipper.service.availability;

import com.tnt.skipper.model.availability.AvailabilityConfig;
import com.tnt.skipper.repository.availability.AvailabilityConfigRepository;
import com.tnt.skipper.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 *
 * @author TnT
 *
 */
@Service(AvailabilityConfigService.SPRING_KEY)
public class AvailabilityConfigService extends AbstractService<AvailabilityConfig, AvailabilityConfigRepository> {
	public static final String SPRING_KEY = "com.tnt.skipper.service.availability.AvailabilityConfigService";

	/**
	 * Constructor
	 *
	 * @param repo
	 */
	@Autowired
	public AvailabilityConfigService(AvailabilityConfigRepository repo) {
		super(repo);
	}
}
