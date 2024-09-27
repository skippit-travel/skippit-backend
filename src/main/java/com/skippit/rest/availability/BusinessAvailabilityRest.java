package com.skippit.rest.availability;

import com.skippit.dto.availability.AvailabilityDateDto;
import com.skippit.dto.availability.AvailabilityDto;
import com.skippit.model.availability.Availability;
import com.skippit.model.availability.AvailabilityDate;
import com.skippit.model.product.crew.Crew;
import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import com.skippit.service.availability.AvailabilityService;
import com.skippit.service.product.crew.CrewService;
import com.skippit.transform.TransformAvailability;
import com.skippit.transform.TransformAvailabilityDate;
import com.skippit.utils.ActiveTimezones;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skippit.rest.api-url}/business/listings/skippers/{crewId}/availability")
public class BusinessAvailabilityRest {

	private final CrewService crewService;
	private final AvailabilityService availabilityService;

	/**
	 * Constructor
	 *
	 * @param crewService CrewService
	 * @param availabilityService AvailabilityService
	 */
	@Autowired
	public BusinessAvailabilityRest(
			CrewService crewService,
			AvailabilityService availabilityService
	) {
		this.crewService = crewService;
		this.availabilityService = availabilityService;
	}

	/**
	 *
     * @param user The logged-in user
	 * @param crewId The crew id
	 * @return AvailabilityDto
	 */
	@GetMapping
	public ResponseEntity<AvailabilityDto> get(@CurrentUser AuthUser user, @PathVariable Long crewId) {
        var crew = crewService.findByUserAndCrew(user.getId(), crewId);
        if (crew.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        var availability = crew.map(Crew::getAvailability)
                .orElse(new Availability());

        return ResponseEntity.ok(TransformAvailability.toDto(availability, true, ActiveTimezones.EUROPE_ATHENS));
	}

    /**
     *
     * @param user The logged-in user
     * @param dto Availability options to be saved
     * @return The response
     */
    @PostMapping
    public ResponseEntity<AvailabilityDto> post(@CurrentUser AuthUser user, @PathVariable Long crewId, @RequestBody AvailabilityDto dto) {

        Crew crew = crewService.findByUserAndCrew(user.getId(), crewId).orElse(null);
        if (crew == null) {
            return ResponseEntity.notFound().build();
        }

        Availability availability = Optional.ofNullable(crew.getAvailability())
                .orElse(availabilityService.save(TransformAvailability.get(crew)));

        TransformAvailability.copyOptionsFromDto(availability, dto);
        availability = availabilityService.save(availability);
        return ResponseEntity.ok(TransformAvailability.toDto(availability, false, null));
    }

    /**
     *
     * @param user AuthUser
     * @param crewId Long
     * @param startDate LocalDate
     * @param endDate LocalDate
     * @param amount Integer
     * @param discount Integer
     * @return List<AvailabilityDateDto>
     */
    @PostMapping("/dates")
    public ResponseEntity<List<AvailabilityDateDto>> post(
            @CurrentUser AuthUser user,
            @PathVariable Long crewId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDate endDate,
            @RequestParam Integer amount,
            @RequestParam(required = false) Integer discount
    ) {

        if (amount <= 0) {
            return ResponseEntity.badRequest().build();
        }

        var crew = crewService.findByUserAndCrew(user.getId(), crewId).orElse(null);
        if (crew == null) {
            return ResponseEntity.notFound().build();
        }

        // Delete the dates from startDate to endDate for crew
        availabilityService.deleteDates(crew.getId(), startDate, endDate);

        // Get the availability data for crew
        Availability availability = availabilityService.findByProductId(crew.getId())
                .orElseGet(() -> availabilityService.save(TransformAvailability.get(crew)));

        // Replace the deleted dates with the new ones
        List<AvailabilityDate> dates = TransformAvailabilityDate.get(availability, startDate, endDate, amount, discount);
        availabilityService.saveDates(dates);

        return ResponseEntity.ok(
            dates.stream()
                .map(TransformAvailabilityDate::toDto)
                .toList()
        );
    }

    /**
     * Deletes future availability dates for a crew and returns a response entity with no content.
     *
     * @param user The logged-in user.
     * @param crewId The ID of the crew.
     * @return ResponseEntity<Void>
     */
    @DeleteMapping
    public ResponseEntity<Void> delete(@CurrentUser AuthUser user, @PathVariable Long crewId) {
        var crew = crewService.findByUserAndCrew(user.getId(), crewId).orElse(null);
        if (crew == null) {
            return ResponseEntity.notFound().build();
        }

        availabilityService.deleteFutureDatesByProduct(crew.getId(), ActiveTimezones.EUROPE_ATHENS);
        return ResponseEntity.ok().build();
    }
}
