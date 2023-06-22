package com.tnt.skipper.rest.business.availability;

import com.tnt.skipper.dto.availability.AvailabilityDto;
import com.tnt.skipper.dto.base.BaseModelDto;
import com.tnt.skipper.model.account.Account;
import com.tnt.skipper.model.availability.Availability;
import com.tnt.skipper.model.availability.AvailabilityDate;
import com.tnt.skipper.model.availability.AvailabilityPeriod;
import com.tnt.skipper.model.base.BaseModel;
import com.tnt.skipper.security.model.AuthUser;
import com.tnt.skipper.security.utils.CurrentUser;
import com.tnt.skipper.service.account.AccountService;
import com.tnt.skipper.service.availability.AvailabilityService;
import com.tnt.skipper.transform.TransformAvailability;
import com.tnt.skipper.transform.TransformAvailabilityDate;
import com.tnt.skipper.transform.TransformAvailabilityPeriod;
import com.tnt.skipper.utils.ListUtils;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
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

        List<LocalDate> datesFromDto = dto.getAvailabilityPeriods()
                .stream()
                .flatMap(period -> period.getDates().stream())
                .toList();

        List<Long> periodsToDelete = availability.getAvailabilityPeriods()
                .stream()
                .map(BaseModel::getId)
                .filter(Predicate.not(periodIds::contains))
                .toList();

        List<Long> datesToDelete = availability.getAvailabilityPeriods()
                .stream()
                .flatMap(period -> period.getAvailabilityDates().stream())
                .filter(date -> !datesFromDto.contains(date.getDate()))
                .map(AvailabilityDate::getId)
                .toList();

        // Delete old dates
        if ( !ListUtils.isEmpty(datesToDelete) ) {
            availabilityService.deleteDates(datesToDelete);
        }

        // Delete old availabilities
        if ( !ListUtils.isEmpty(periodsToDelete) ) {
            availabilityService.deletePeriods(periodsToDelete);
        }

		// Save new availabilities
		TransformAvailability.copyFromDto(availability, dto);
        var availabilityNew = availabilityService.save(availability);

        // Save availability periods
        List<AvailabilityPeriod> periods = dto.getAvailabilityPeriods()
                .stream()
                .map(period -> TransformAvailabilityPeriod.fromDto(availabilityNew, period))
                .toList();
        availabilityService.savePeriods(periods);

//        // Save availability dates
//        List<AvailabilityDate> dates = periods.stream()
//                .flatMap(period -> period.getDates().stream()
//                    .map(date -> TransformAvailabilityDate.fromDto(period, date))
//                )
//                .toList();
//        availabilityService.saveDates(dates);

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
