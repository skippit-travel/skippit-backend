package com.tnt.skipper.service.availability;

import com.tnt.skipper.model.account.business.BusinessAccount;
import com.tnt.skipper.model.availability.Availability;
import com.tnt.skipper.model.availability.AvailabilityItem;
import com.tnt.skipper.repository.availability.AvailabilityItemRepository;
import com.tnt.skipper.repository.availability.AvailabilityRepository;
import com.tnt.skipper.service.AbstractService;
import com.tnt.skipper.specifications.availability.AvailabilityItemSpec;
import com.tnt.skipper.specifications.availability.AvailabilitySpec;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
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

	/**
	 * Get availability items for account between dates from and to
	 *
	 * @param account
	 * @param from
	 * @param to
	 * @return
	 */
	public List<AvailabilityItem> getItemsForAccountBetweenDates(Long account, LocalDate from, LocalDate to) {
		Specification<AvailabilityItem> specs = Specification
				.where(AvailabilityItemSpec.account(account))
				.and(AvailabilityItemSpec.inDates(from, to));
		return availabilityItemRepository.findAll(specs);
	}

	/**
	 * Delete all account availabilities except for ids
	 *
	 * @param account
	 * @param ids
	 */
	public void deleteAvailabilities(Long account, List<Long> ids) {
		getRepo().deleteByAccountIdAndIdNotIn(account, ids);
	}

	/**
	 * Delete all availability items except for ids
	 * @param ids
	 */
	public void deleteAvailabilityItems(List<Long> availabilities, List<Long> ids) {
		availabilityItemRepository.deleteByAvailabilityIdInAndIdNotIn(availabilities, ids);
	}
}
