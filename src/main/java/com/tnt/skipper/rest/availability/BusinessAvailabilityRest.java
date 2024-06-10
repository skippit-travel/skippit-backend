package com.tnt.skipper.rest.availability;

import com.tnt.skipper.dto.availability.AvailabilityDateDto;
import com.tnt.skipper.dto.availability.AvailabilityDto;
import com.tnt.skipper.model.availability.Availability;
import com.tnt.skipper.model.availability.AvailabilityDate;
import com.tnt.skipper.model.product.crew.Crew;
import com.tnt.skipper.security.model.AuthUser;
import com.tnt.skipper.security.utils.CurrentUser;
import com.tnt.skipper.service.availability.AvailabilityService;
import com.tnt.skipper.service.product.crew.CrewService;
import com.tnt.skipper.transform.TransformAvailability;
import com.tnt.skipper.transform.TransformAvailabilityDate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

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
	public ResponseEntity<AvailabilityDto> get(
            @CurrentUser AuthUser user,
            @PathVariable Long crewId,
            @RequestHeader(value = "Timezone", required = false) String timezone
    ) {
		return crewService.findByUserAndCrew(user.getId(), crewId)
            .map(Crew::getAvailability)
            .map(availability -> TransformAvailability.toDto(availability, true, timezone))
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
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

        Availability availability = crew.getAvailability();
        if (availability == null) {
            availability = availabilityService.save(TransformAvailability.get(crew));
        }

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
     * @return Void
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

        var crew = crewService.findByUserAndCrew(user.getId(), crewId).orElse(null);
        if (crew == null) {
            return ResponseEntity.notFound().build();
        }

        // Delete the dates from startDate to endDate for crew
        availabilityService.deleteDates(crew.getId(), startDate, endDate);

        // Get the availability data for crew
        Availability availability = availabilityService.findByCrewId(crew.getId())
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

    @DeleteMapping
    public ResponseEntity<Void> delete(
            @CurrentUser AuthUser user,
            @PathVariable Long crewId,
            @RequestHeader(value = "Timezone", required = false) String timezone
    ) {
        var crew = crewService.findByUserAndCrew(user.getId(), crewId).orElse(null);
        if (crew == null) {
            return ResponseEntity.notFound().build();
        }

        availabilityService.deleteFutureDatesByCrew(crew.getId(), timezone);
        return ResponseEntity.ok().build();
    }
}
