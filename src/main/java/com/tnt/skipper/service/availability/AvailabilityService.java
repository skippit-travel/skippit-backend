package com.tnt.skipper.service.availability;

import com.tnt.skipper.model.availability.Availability;
import com.tnt.skipper.repository.availability.AvailabilityRepository;
import com.tnt.skipper.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 *
 * @author TnT
 *
 */
@Service(AvailabilityService.SPRING_KEY)
public class AvailabilityService extends AbstractService<Availability, AvailabilityRepository> {
	public static final String SPRING_KEY = "com.tnt.skipper.service.availability.AvailabilityService";

	/**
	 * Constructor
	 *
	 * @param repo
	 */
	@Autowired
	public AvailabilityService(AvailabilityRepository repo) {
		super(repo);
	}
}
