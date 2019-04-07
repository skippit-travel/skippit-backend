package com.tnt.skipper.rest.availability;

import com.tnt.skipper.dto.availability.AvailabilityConfigDto;
import com.tnt.skipper.dto.base.BaseModelDto;
import com.tnt.skipper.model.account.business.BusinessAccount;
import com.tnt.skipper.model.availability.Availability;
import com.tnt.skipper.model.availability.AvailabilityConfig;
import com.tnt.skipper.model.base.BaseModel;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.service.account.business.BusinessAccountService;
import com.tnt.skipper.service.availability.AvailabilityConfigService;
import com.tnt.skipper.service.availability.AvailabilityService;
import com.tnt.skipper.transform.TransformAvailbilityConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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

	private AvailabilityService availabilityService;
	private BusinessAccountService businessAccountService;
	private AvailabilityConfigService availabilityConfigService;

	/**
	 * Constructor
	 *
	 * @param availabilityService
	 */
	@Autowired
	public AvailabilityRest(AvailabilityService availabilityService, BusinessAccountService businessAccountService, AvailabilityConfigService availabilityConfigService) {
		this.availabilityService = availabilityService;
		this.businessAccountService = businessAccountService;
		this.availabilityConfigService = availabilityConfigService;
	}

	/**
	 *
	 * @param user
	 * @return
	 */
	@GetMapping
	public ResponseEntity<?> get(@AuthenticationPrincipal User user) {

		// Find the availabilities for user's account
		BusinessAccount account = businessAccountService.findByUser(user.getId());
		AvailabilityConfig availabilityConfig = account.getAvailabilityConfig();
//		List<AvailabilityDto> dtos = account.getAvailabilities()
//				.stream()
//				.map(TransformAvailability::toDto)
//				.collect(Collectors.toList());

		// Send the response
		return ResponseEntity.ok(TransformAvailbilityConfig.toDto(availabilityConfig));

	}

	/**
	 *
	 * @param accountId
	 * @return
	 */
	@GetMapping(params = {"accountId"})
	public ResponseEntity<?> get(@RequestParam Long accountId) {

		// Find the availabilities for user's account by id
		BusinessAccount account = businessAccountService.findOne(accountId);
		AvailabilityConfig availabilityConfig = account.getAvailabilityConfig();
//		List<AvailabilityDto> dtos = account.getAvailabilities()
//				.stream()
//				.map(TransformAvailability::toDto)
//				.collect(Collectors.toList());

		// Send the response
		return ResponseEntity.ok(TransformAvailbilityConfig.toDto(availabilityConfig));
	}

	/**
	 *
	 * @param user
	 * @param dto
	 * @return
	 */
	@PostMapping
	public ResponseEntity<?> post(@AuthenticationPrincipal User user, @RequestBody @Valid AvailabilityConfigDto dto) {

		BusinessAccount account = businessAccountService.findByUser(user.getId());

		AvailabilityConfig availabilityConfig = TransformAvailbilityConfig.fromDto(account, dto);
		availabilityConfig = availabilityConfigService.save(availabilityConfig);

//		// Transform DTOs to entities
//		List<Availability> availabilities = dto.getAvailabilities()
//				.stream()
//				.map(av -> TransformAvailability.fromDto(account, av))
//				.collect(Collectors.toList());
//
//		// Save the availabilities
//		availabilities = StreamSupport.stream(availabilityService.save(availabilities).spliterator(), false)
//				.collect(Collectors.toList());
		List<Availability> availabilities = availabilityConfig.getAvailabilities();

		List<Long> availabilityIds = availabilities
				.stream()
				.map(BaseModel::getId)
				.collect(Collectors.toList());

		List<Long> itemIds = availabilities
				.stream()
				.flatMap(a -> a.getItems().stream().map(BaseModel::getId))
				.collect(Collectors.toList());

		// Delete old availabilities and availability items
		availabilityService.deleteByAvailabilityConfigIdAndIdNotIn(account.getId(), availabilityIds);
		availabilityService.deleteByAvailabilityIdInAndIdNotIn(availabilityIds, itemIds);

		// Save and setup response
		List<BaseModelDto> response = availabilities
				.stream()
				.map(BaseModel::getId)
				.map(BaseModelDto::new)
				.collect(Collectors.toList());

		// Send the response
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	/**
	 *
	 * @return
	 */
	@DeleteMapping(value = "/{id}")
	public ResponseEntity<?> delete(@PathVariable Long id) {

		// Delete the availability by id
		availabilityService.delete(id);

		// Send the response
		return ResponseEntity.ok(HttpStatus.OK);
	}
}
