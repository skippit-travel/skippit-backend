package com.tnt.skipper.rest.admin;

import com.tnt.skipper.dto.base.BaseModelDto;
import com.tnt.skipper.dto.validation.ErrorDto;
import com.tnt.skipper.nausys.service.NausysFacade;
import com.tnt.skipper.security.model.AuthUser;
import com.tnt.skipper.security.utils.CurrentUser;
import com.tnt.skipper.service.admin.NausysSyncService;
import com.tnt.skipper.service.message.ErrorService;
import com.tnt.skipper.utils.RestUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
    public ResponseEntity<Serializable> getLastSynced(@CurrentUser AuthUser user) {
        if ( !RestUtils.isAdmin(user) ) {
            logger.info("Forbidden action get last nausys synced");
            ErrorDto error = errorService.getError("error.forbidden");
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(error);
        }

        var lastSync = nausysSyncService.getLastSync()
                .map(nausysSync -> BaseModelDto.builder()
                        .id(nausysSync.getId())
                        .insertedAt(nausysSync.getInsertedAt())
                        .build()
                )
                .orElse(null);

        return ResponseEntity.ok(lastSync);
    }

    /**
     * Sync all Nausys catalogue
     *
     * @param user Logged in user
     * @return Serializable
     */
    @PostMapping("/sync")
    public ResponseEntity<Serializable> sync(@CurrentUser AuthUser user) {
        if ( !RestUtils.isAdmin(user) ) {
            logger.info("Forbidden action sync nausys");
            ErrorDto error = errorService.getError("error.forbidden");
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(error);
        }

        var nausysSync = nausysFacade.sync();
        logger.info("Nausys catalogue synced");

        var lastSync = BaseModelDto.builder()
                .id(nausysSync.getId())
                .insertedAt(nausysSync.getInsertedAt())
                .build();

        return ResponseEntity.ok(lastSync);
    }
}
