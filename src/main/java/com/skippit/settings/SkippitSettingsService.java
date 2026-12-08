package com.skippit.settings;

import com.skippit.common.AbstractService;
import org.springframework.stereotype.Service;

@Service
public class SkippitSettingsService extends AbstractService<SkippitSettings, SkippitSettingsRepository> {
    private SkippitSettings skippitSettings;

    protected SkippitSettingsService(SkippitSettingsRepository repo) {
        super(repo);
    }

    public SkippitSettings settings() {
        if (skippitSettings == null) {
            skippitSettings = repo
                .findAll()
                .stream()
                .findFirst()
                .orElse(new SkippitSettings());
        }
        return skippitSettings;
    }

    @Override
    public SkippitSettings save(SkippitSettings settings) {
        settings = repo.save(settings);
        skippitSettings = settings;
        return skippitSettings;
    }
}
