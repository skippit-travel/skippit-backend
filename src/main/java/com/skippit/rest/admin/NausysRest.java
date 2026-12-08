package com.skippit.rest.admin;

import com.skippit.dto.admin.LastNausysSyncDto;
import com.skippit.dto.base.BaseModelDto;
import com.skippit.model.admin.NausysSyncType;
import com.skippit.model.product.BookingManagerSource;
import com.skippit.nausys.service.NausysFacade;
import com.skippit.service.admin.NausysSyncService;
import com.skippit.service.availability.AvailabilityService;
import org.springframework.http.ResponseEntity;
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
    public ResponseEntity<LastNausysSyncDto> getLastSynced() {
        return ResponseEntity.ok(nausysSyncService.getLastSync());
    }

    @PostMapping("/sync/{type}")
    public ResponseEntity<BaseModelDto> sync(@PathVariable String type) {
        var nausysSync = nausysFacade.sync(NausysSyncType.valueOf(type.toUpperCase()));
        var lastSync = BaseModelDto.builder()
            .id(nausysSync.getId())
            .insertedAt(nausysSync.getInsertedAt())
            .build();

        return ResponseEntity.ok(lastSync);
    }

    @DeleteMapping("/availabilities")
    public ResponseEntity<Void> deleteAvailabilities() {
        availabilityService.deleteDatesBySource(BookingManagerSource.NAUSYS);
        return ResponseEntity.ok().build();
    }
}
