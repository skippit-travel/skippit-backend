package com.tnt.skipper.rest.admin;

import com.tnt.skipper.model.admin.CommissionType;
import com.tnt.skipper.model.admin.SkippitSettings;
import com.tnt.skipper.security.model.AuthUser;
import com.tnt.skipper.security.utils.CurrentUser;
import com.tnt.skipper.service.admin.SkippitSettingsService;
import com.tnt.skipper.utils.RestUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skippit.rest.admin-url}/settings")
public class SkippitSettingsRest {
    private final Logger logger = LoggerFactory.getLogger(SkippitSettingsRest.class);

    private final SkippitSettingsService skippitSettingsService;

    /**
     * Constructor
     *
     * @param skippitSettingsService SkippitSettingsService
     */
    @Autowired
    public SkippitSettingsRest(SkippitSettingsService skippitSettingsService) {
        this.skippitSettingsService = skippitSettingsService;
    }

    @GetMapping
    public ResponseEntity<SkippitSettings> get(@CurrentUser AuthUser user) {
        logger.info("Admin: Fetching skippit settings");

        if ( !RestUtils.isAdmin(user) ) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .build();
        }

        var settings = skippitSettingsService.settings();
        return ResponseEntity.ok(settings);
    }

    @PutMapping
    public ResponseEntity<SkippitSettings> update(@CurrentUser AuthUser user, @RequestBody SkippitSettings settings) {
        logger.info("Admin: Update skippit settings");

        if ( !RestUtils.isAdmin(user) ) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .build();
        }

        skippitSettingsService.save(settings);
        return ResponseEntity
                .ok()
                .build();
    }
}
