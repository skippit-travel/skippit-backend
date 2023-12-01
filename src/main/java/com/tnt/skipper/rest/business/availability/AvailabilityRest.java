package com.tnt.skipper.rest.business.availability;

import com.tnt.skipper.dto.availability.AvailabilityDto;
import com.tnt.skipper.dto.base.BaseModelDto;
import com.tnt.skipper.model.product.crew.Crew;
import com.tnt.skipper.model.availability.Availability;
import com.tnt.skipper.model.base.BaseModel;
import com.tnt.skipper.security.model.AuthUser;
import com.tnt.skipper.security.utils.CurrentUser;
import com.tnt.skipper.service.product.crew.CrewService;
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

	private final CrewService crewService;
	private final AvailabilityService availabilityService;

	/**
	 * Constructor
	 *
	 * @param crewService CrewService
	 * @param availabilityService AvailabilityService
	 */
	@Autowired
	public AvailabilityRest(
			CrewService crewService,
			AvailabilityService availabilityService
	) {
		this.crewService = crewService;
		this.availabilityService = availabilityService;
	}

	/**
	 *
	 * @param user Logged in user
	 * @return The response
	 */
	@GetMapping
	public ResponseEntity<Object> get(@CurrentUser AuthUser user) {

		// Find the availabilities for crew
		Crew crew = crewService.findByUser(user.getId());
		if ( crew == null ) {
			return ResponseEntity.ok("");
		}
		Availability availability = crew.getAvailability();

		// Send the response
		return ResponseEntity.ok(TransformAvailability.toDto(availability));

	}

	/**
	 * Get availabilities by crew
	 *
	 * @param crewId The crew id
	 * @return The response
	 */
	@GetMapping(params = {"crewId"})
	public ResponseEntity<Object> get(@RequestParam Long crewId) {

		// Find the availabilities for crew by id
		Crew crew = crewService.findOne(crewId);
		Availability availability = crew.getAvailability();

		// Send the response
		return ResponseEntity.ok(TransformAvailability.toDto(availability));
	}

	/**
	 *
	 * @param user The logged-in user
	 * @param dto Availability to be saved
	 * @return The response
	 */
	@PostMapping
	public ResponseEntity<Object> post(@CurrentUser AuthUser user, @RequestBody @Valid AvailabilityDto dto) {

		Crew crew = crewService.findByUser(user.getId());
        Availability availability = availabilityService.findByCrewId(crew.getId())
                .orElseGet(() -> availabilityService.save(TransformAvailability.get(crew)));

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
