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
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping(value = "/api/business/listings/skippers/{crewId}/availability")
public class BusinessAvailabilityRest {
    private final CrewService crewService;
    private final AvailabilityService availabilityService;

    public BusinessAvailabilityRest(
            CrewService crewService,
            AvailabilityService availabilityService
    ) {
        this.crewService = crewService;
        this.availabilityService = availabilityService;
    }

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

    @PostMapping
    public ResponseEntity<AvailabilityDto> post(@CurrentUser AuthUser user, @PathVariable Long crewId, @RequestBody AvailabilityDto dto) {
        Crew crew = crewService.findByUserAndCrew(user.getId(), crewId).orElse(null);
        if (crew == null) {
            return ResponseEntity.notFound().build();
        }

        Availability availability = Optional.ofNullable(crew.getAvailability())
                .orElseGet(() -> availabilityService.save(TransformAvailability.get(crew)));

        TransformAvailability.copyOptionsFromDto(availability, dto);
        availability = availabilityService.save(availability);
        return ResponseEntity.ok(TransformAvailability.toDto(availability, false, null));
    }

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

        List<AvailabilityDate> dates = availabilityService.replaceDates(crew, startDate, endDate, amount, discount);

        return ResponseEntity.ok(
            dates.stream()
                .map(TransformAvailabilityDate::toDto)
                .toList()
        );
    }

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
