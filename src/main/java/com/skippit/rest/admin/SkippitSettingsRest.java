package com.skippit.rest.admin;

import com.skippit.model.admin.SkippitSettings;
import com.skippit.service.admin.SkippitSettingsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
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
    public ResponseEntity<SkippitSettings> get() {
        logger.info("Admin: Fetching skippit settings");

        var settings = skippitSettingsService.settings();
        return ResponseEntity.ok(settings);
    }

    @PutMapping
    public ResponseEntity<SkippitSettings> update(@RequestBody SkippitSettings settings) {
        logger.info("Admin: Update skippit settings");

        skippitSettingsService.save(settings);
        return ResponseEntity
                .ok()
                .build();
    }
}
