package com.skippit.rest.admin;

import com.skippit.dto.admin.LastNausysSyncDto;
import com.skippit.dto.base.BaseModelDto;
import com.skippit.model.admin.NausysSyncType;
import com.skippit.model.product.BookingManagerSource;
import com.skippit.nausys.service.NausysFacade;
import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import com.skippit.service.admin.NausysSyncService;
import com.skippit.service.availability.AvailabilityService;
import com.skippit.utils.RestUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "${skippit.rest.admin-url}/nausys")
public class NausysRest {
    private final Logger logger = LoggerFactory.getLogger(NausysRest.class);

    private final NausysFacade nausysFacade;
    private final NausysSyncService nausysSyncService;
    private final AvailabilityService availabilityService;

    /**
     * Constructor
     *
     * @param nausysFacade NausysFacade
     * @param nausysSyncService NausysSyncService
     * @param availabilityService AvailabilityService
     */
    @Autowired
    public NausysRest(NausysFacade nausysFacade, NausysSyncService nausysSyncService, AvailabilityService availabilityService) {
        this.nausysFacade = nausysFacade;
        this.nausysSyncService = nausysSyncService;
        this.availabilityService = availabilityService;
    }

    /**
     * Get sync date and time of Nausys catalogue
     *
     * @param user Logged in user
     * @return Serializable
     */
    @GetMapping("/sync")
    public ResponseEntity<LastNausysSyncDto> getLastSynced(@CurrentUser AuthUser user) {
        if ( !RestUtils.isAdmin(user) ) {
            logger.info("Forbidden action get last nausys synced");
            return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .build();
        }
        return ResponseEntity.ok(nausysSyncService.getLastSync());
    }

    /**
     * Sync all Nausys catalogue
     *
     * @param user Logged in user
     * @return Serializable
     */
    @PostMapping("/sync/{type}")
    public ResponseEntity<BaseModelDto> sync(@CurrentUser AuthUser user, @PathVariable String type) {
        if ( !RestUtils.isAdmin(user) ) {
            logger.info("Forbidden action sync nausys");
            return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .build();
        }

        var nausysSync = nausysFacade.sync(NausysSyncType.valueOf(type.toUpperCase()));
        var lastSync = BaseModelDto.builder()
            .id(nausysSync.getId())
            .insertedAt(nausysSync.getInsertedAt())
            .build();

        return ResponseEntity.ok(lastSync);
    }

    /**
     * Deletes availability dates sourced from the Nausys booking manager.
     *
     * @param user AuthUser - The currently authenticated user
     * @return ResponseEntity<Void>
     */
    @DeleteMapping("/availabilities")
    public ResponseEntity<Void> deleteAvailabilities(@CurrentUser AuthUser user) {
        if ( !RestUtils.isAdmin(user) ) {
            logger.info("Forbidden action delete nausys availabilities");
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .build();
        }

        availabilityService.deleteDatesBySource(BookingManagerSource.NAUSYS);
        return ResponseEntity.ok().build();
    }
}
