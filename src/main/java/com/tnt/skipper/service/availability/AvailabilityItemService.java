package com.tnt.skipper.service.availability;

import com.tnt.skipper.model.availability.AvailabilityItem;
import com.tnt.skipper.repository.availability.AvailabilityItemRepository;
import com.tnt.skipper.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 *
 * @author TnT
 *
 */
@Service(AvailabilityItemService.SPRING_KEY)
public class AvailabilityItemService extends AbstractService<AvailabilityItem, AvailabilityItemRepository> {
	public static final String SPRING_KEY = "com.tnt.skipper.service.availability.AvailabilityItemService";

	/**
	 * Constructor
	 *
	 * @param repo
	 */
	@Autowired
	public AvailabilityItemService(AvailabilityItemRepository repo) {
		super(repo);
	}
}
