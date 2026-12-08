package com.skippit.rest.admin;

import com.skippit.model.admin.SkippitSettings;
import com.skippit.service.admin.SkippitSettingsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/api/admin/settings")
public class SkippitSettingsRest {
    private final Logger logger = LoggerFactory.getLogger(SkippitSettingsRest.class);

    private final SkippitSettingsService skippitSettingsService;

    public SkippitSettingsRest(SkippitSettingsService skippitSettingsService) {
        this.skippitSettingsService = skippitSettingsService;
    }

    @GetMapping
    public SkippitSettings get() {
        logger.info("Admin: Fetching skippit settings");

        return skippitSettingsService.settings();
    }

    @PutMapping
    public void update(@RequestBody SkippitSettings settings) {
        logger.info("Admin: Update skippit settings");

        skippitSettingsService.save(settings);
    }
}
