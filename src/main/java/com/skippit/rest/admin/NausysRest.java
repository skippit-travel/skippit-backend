package com.skippit.rest.admin;

import com.skippit.dto.admin.LastNausysSyncDto;
import com.skippit.dto.base.BaseModelDto;
import com.skippit.dto.validation.ErrorDto;
import com.skippit.model.admin.NausysSyncType;
import com.skippit.nausys.service.NausysFacade;
import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import com.skippit.service.admin.NausysSyncService;
import com.skippit.service.message.ErrorService;
import com.skippit.utils.RestUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.Serializable;

@RestController
@RequestMapping(value = "${skippit.rest.admin-url}/nausys")
public class NausysRest {
    private final Logger logger = LoggerFactory.getLogger(NausysRest.class);

    private final NausysFacade nausysFacade;
    private final ErrorService errorService;
    private final NausysSyncService nausysSyncService;

    /**
     * Constructor
     *
     * @param nausysFacade NausysFacade
     * @param errorService ErrorService
     * @param nausysSyncService NausysSyncService
     */
    @Autowired
    public NausysRest(NausysFacade nausysFacade, ErrorService errorService, NausysSyncService nausysSyncService) {
        this.nausysFacade = nausysFacade;
        this.errorService = errorService;
        this.nausysSyncService = nausysSyncService;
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
}
