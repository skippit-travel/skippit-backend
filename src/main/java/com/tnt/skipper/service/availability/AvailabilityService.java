package com.tnt.skipper.service.availability;

import com.tnt.skipper.model.availability.Availability;
import com.tnt.skipper.model.availability.AvailabilityItem;
import com.tnt.skipper.repository.availability.AvailabilityItemRepository;
import com.tnt.skipper.repository.availability.AvailabilityRepository;
import com.tnt.skipper.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 *
 * @author TnT
 *
 */
@Service(AvailabilityService.SPRING_KEY)
public class AvailabilityService extends AbstractService<Availability, AvailabilityRepository> {
	public static final String SPRING_KEY = "com.tnt.skipper.service.availability.AvailabilityService";

	private AvailabilityItemRepository availabilityItemRepository;

	/**
	 * Constructor
	 *
	 * @param repo
	 */
	@Autowired
	public AvailabilityService(AvailabilityRepository repo, AvailabilityItemRepository availabilityItemRepository) {
		super(repo);
		this.availabilityItemRepository = availabilityItemRepository;
	}

//	public void saveAvailabilities(List<Availability> availabilities) {
//		List<AvailabilityItem> items = availabilityItemRepository.saveAll(availabilities)
//	}
}
