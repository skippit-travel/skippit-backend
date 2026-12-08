package com.skippit.nausys;

import com.skippit.availability.AvailabilityService;
import com.skippit.product.BookingManagerSource;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/api/admin/nausys")
public class NausysRest {
    private final NausysFacade nausysFacade;
    private final NausysSyncService nausysSyncService;
    private final AvailabilityService availabilityService;

    public NausysRest(NausysFacade nausysFacade, NausysSyncService nausysSyncService, AvailabilityService availabilityService) {
        this.nausysFacade = nausysFacade;
        this.nausysSyncService = nausysSyncService;
        this.availabilityService = availabilityService;
    }

    @GetMapping("/sync")
    public LastNausysSyncDto getLastSynced() {
        return nausysSyncService.getLastSync();
    }

    @PostMapping("/sync/{type}")
    public NausysSyncResponse sync(@PathVariable String type) {
        return NausysSyncResponse.from(nausysFacade.sync(NausysSyncType.valueOf(type.toUpperCase())));
    }

    @DeleteMapping("/availabilities")
    public void deleteAvailabilities() {
        availabilityService.deleteDatesBySource(BookingManagerSource.NAUSYS);
    }
}
