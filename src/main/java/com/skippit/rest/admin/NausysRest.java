package com.skippit.rest.admin;

import com.skippit.dto.admin.LastNausysSyncDto;
import com.skippit.dto.base.BaseModelDto;
import com.skippit.model.admin.NausysSyncType;
import com.skippit.model.product.BookingManagerSource;
import com.skippit.nausys.service.NausysFacade;
import com.skippit.service.admin.NausysSyncService;
import com.skippit.service.availability.AvailabilityService;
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
    public BaseModelDto sync(@PathVariable String type) {
        var nausysSync = nausysFacade.sync(NausysSyncType.valueOf(type.toUpperCase()));
        return BaseModelDto.builder()
            .id(nausysSync.getId())
            .insertedAt(nausysSync.getInsertedAt())
            .build();
    }

    @DeleteMapping("/availabilities")
    public void deleteAvailabilities() {
        availabilityService.deleteDatesBySource(BookingManagerSource.NAUSYS);
    }
}
