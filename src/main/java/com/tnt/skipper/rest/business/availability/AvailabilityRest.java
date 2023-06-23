package com.tnt.skipper.rest.business.availability;

import com.tnt.skipper.dto.availability.AvailabilityDto;
import com.tnt.skipper.dto.base.BaseModelDto;
import com.tnt.skipper.model.account.Account;
import com.tnt.skipper.model.availability.Availability;
import com.tnt.skipper.model.base.BaseModel;
import com.tnt.skipper.security.model.AuthUser;
import com.tnt.skipper.security.utils.CurrentUser;
import com.tnt.skipper.service.account.AccountService;
import com.tnt.skipper.service.availability.AvailabilityService;
import com.tnt.skipper.transform.TransformAvailability;
import com.tnt.skipper.utils.ListUtils;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.function.Predicate;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skippit.rest.api-url}/availabilities")
public class AvailabilityRest {

	private final AccountService accountService;
	private final AvailabilityService availabilityService;

	/**
	 * Constructor
	 *
	 * @param accountService BusinessAccountService
	 * @param availabilityService AvailabilityService
	 */
	@Autowired
	public AvailabilityRest(
			AccountService accountService,
			AvailabilityService availabilityService
	) {
		this.accountService = accountService;
		this.availabilityService = availabilityService;
	}

	/**
	 *
	 * @param user Logged in user
	 * @return The response
	 */
	@GetMapping
	public ResponseEntity<Object> get(@CurrentUser AuthUser user) {

		// Find the availabilities for user's account
		Account account = accountService.findByUser(user.getId());
		if ( account == null ) {
			return ResponseEntity.ok("");
		}
		Availability availability = account.getAvailability();

		// Send the response
		return ResponseEntity.ok(TransformAvailability.toDto(availability));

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
		Account account = accountService.findOne(accountId);
		Availability availability = account.getAvailability();

		// Send the response
		return ResponseEntity.ok(TransformAvailability.toDto(availability));
	}

	/**
	 *
	 * @param user The logged in user
	 * @param dto Availability to be saved
	 * @return The response
	 */
	@PostMapping
	public ResponseEntity<Object> post(@CurrentUser AuthUser user, @RequestBody @Valid AvailabilityDto dto) {

		Account account = accountService.findByUser(user.getId());
        Availability availability = availabilityService.findByAccountId(account.getId())
                .orElseGet(() -> availabilityService.save(TransformAvailability.get(account)));

        List<Long> periodIds = dto.getAvailabilityPeriods()
                .stream()
                .map(BaseModelDto::getId)
                .toList();

        List<Long> periodsToDelete = availability.getAvailabilityPeriods()
                .stream()
                .map(BaseModel::getId)
                .filter(Predicate.not(periodIds::contains))
                .toList();

        // Delete old periods and dates
        if ( !ListUtils.isEmpty(periodsToDelete) ) {
            availabilityService.deletePeriods(periodsToDelete);
        }

		// Save new availabilities
        // Handles saving all availability, periods and dates
		TransformAvailability.copyFromDto(availability, dto);
        availabilityService.save(availability);

		return ResponseEntity.ok().build();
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
