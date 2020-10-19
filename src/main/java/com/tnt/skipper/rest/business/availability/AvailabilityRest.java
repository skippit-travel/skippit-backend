package com.tnt.skipper.rest.business.availability;

import com.tnt.skipper.config.oauth.resourceserver.AuthUser;
import com.tnt.skipper.config.oauth.resourceserver.CurrentUser;
import com.tnt.skipper.dto.availability.AvailabilityConfigDto;
import com.tnt.skipper.dto.base.BaseModelDto;
import com.tnt.skipper.model.account.business.BusinessAccount;
import com.tnt.skipper.model.availability.Availability;
import com.tnt.skipper.model.availability.AvailabilityConfig;
import com.tnt.skipper.model.base.BaseModel;
import com.tnt.skipper.service.account.business.BusinessAccountService;
import com.tnt.skipper.service.availability.AvailabilityConfigService;
import com.tnt.skipper.service.availability.AvailabilityService;
import com.tnt.skipper.transform.TransformAvailbilityConfig;
import com.tnt.skipper.utils.ListUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skipper.rest.base-url}/availabilities")
public class AvailabilityRest {

	private final AvailabilityService availabilityService;
	private final BusinessAccountService businessAccountService;
	private final AvailabilityConfigService availabilityConfigService;

	/**
	 * Constructor
	 *
	 * @param availabilityService AvailabilityService
	 * @param businessAccountService BusinessAccountService
	 * @param availabilityConfigService AvailabilityConfigService
	 */
	@Autowired
	public AvailabilityRest(
			AvailabilityService availabilityService,
			BusinessAccountService businessAccountService,
			AvailabilityConfigService availabilityConfigService
	) {
		this.availabilityService = availabilityService;
		this.businessAccountService = businessAccountService;
		this.availabilityConfigService = availabilityConfigService;
	}

	/**
	 *
	 * @param user Logged in user
	 * @return The response
	 */
	@GetMapping
	public ResponseEntity<Object> get(@CurrentUser AuthUser user) {

		// Find the availabilities for user's account
		BusinessAccount account = businessAccountService.findByUser(user.getId());
		AvailabilityConfig availabilityConfig = account.getAvailabilityConfig();

		// Send the response
		return ResponseEntity.ok(TransformAvailbilityConfig.toDto(availabilityConfig));

	}

	/**
	 * Get availabilities by account
	 *
	 * @param accountId The account id
	 * @return The response
	 */
	@GetMapping(params = {"accountId"})
	public ResponseEntity<Object> get(@RequestParam Long accountId) {

		// Find the availabilities for user's account by id
		BusinessAccount account = businessAccountService.findOne(accountId);
		AvailabilityConfig availabilityConfig = account.getAvailabilityConfig();

		// Send the response
		return ResponseEntity.ok(TransformAvailbilityConfig.toDto(availabilityConfig));
	}

	/**
	 *
	 * @param user The logged in user
	 * @param dto Availability to be saved
	 * @return The response
	 */
	@PostMapping
	public ResponseEntity<Object> post(@CurrentUser AuthUser user, @RequestBody @Valid AvailabilityConfigDto dto) {

		BusinessAccount account = businessAccountService.findByUser(user.getId());

		if ( dto.getId() != null ) {

			AvailabilityConfig config = availabilityConfigService.findOne(dto.getId());
			List<Availability> availabilities = config.getAvailabilities();

			List<Long> availabilitiesToSave = dto.getAvailabilities()
					.stream()
					.map(BaseModelDto::getId)
					.collect(Collectors.toList());

			List<Long> itemsToSave = dto.getAvailabilities()
					.stream()
					.flatMap(a -> a.getItems().stream())
					.map(BaseModelDto::getId)
					.collect(Collectors.toList());

			List<Long> availabilitiesToDelete = availabilities
					.stream()
					.map(BaseModel::getId)
					// TODO: when upgrade to java 11 use Predicate.not with method reference
					.filter(a -> !availabilitiesToSave.contains(a))
					.collect(Collectors.toList());

			List<Long> itemsToDelete = availabilities
					.stream()
					.flatMap(a -> a.getItems().stream())
					.map(BaseModel::getId)
					.filter(i -> !itemsToSave.contains(i))
					.collect(Collectors.toList());

			// Delete old availabilities and availability items
			if ( !ListUtils.isEmpty(itemsToDelete) ) {
				availabilityService.deleteItemsByIdIn(itemsToDelete);
			}
			if ( !ListUtils.isEmpty(availabilitiesToDelete) ) {
				availabilityService.deleteByIdIn(availabilitiesToDelete);
			}
		}

		// Save new availabilities
		AvailabilityConfig availabilityConfig = TransformAvailbilityConfig.fromDto(account, dto);
		availabilityConfig = availabilityConfigService.save(availabilityConfig);

		// Setup response
		List<BaseModelDto> response = availabilityConfig.getAvailabilities()
				.stream()
				.map(BaseModel::getId)
				.map(BaseModelDto::new)
				.collect(Collectors.toList());

		// Send the response
		return ResponseEntity.ok(response);
	}

	/**
	 *
	 * @param id The availability to be deleted
	 * @return The response
	 */
	@DeleteMapping(value = "/{id}")
	public ResponseEntity<Object> delete(@PathVariable Long id) {

		// Delete the availability by id
		availabilityService.delete(id);

		// Send the response
		return ResponseEntity.ok(HttpStatus.OK);
	}
}
