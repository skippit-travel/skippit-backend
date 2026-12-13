package com.skippit.nausys;

import com.skippit.availability.AvailabilityService;
import com.skippit.provider.ProviderType;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping(value = "/api/admin/nausys")
public class NausysRest {
    private final AvailabilityService availabilityService;

    public NausysRest(AvailabilityService availabilityService) {
        this.availabilityService = availabilityService;
    }

    @DeleteMapping("/availabilities")
    public void deleteAvailabilities() {
        availabilityService.deleteDatesBookedThrough(ProviderType.NAUSYS);
    }
}
