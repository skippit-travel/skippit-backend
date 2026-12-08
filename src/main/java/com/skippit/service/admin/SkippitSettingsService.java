package com.skippit.service.admin;

import com.skippit.model.admin.SkippitSettings;
import com.skippit.repository.admin.SkippitSettingsRepository;
import com.skippit.service.AbstractService;
import org.springframework.stereotype.Service;

@Service
public class SkippitSettingsService extends AbstractService<SkippitSettings, SkippitSettingsRepository> {
    private SkippitSettings skippitSettings;

    protected SkippitSettingsService(SkippitSettingsRepository repo) {
        super(repo);
    }

    public SkippitSettings settings() {
        if (skippitSettings == null) {
            skippitSettings = getRepo()
                .findAll()
                .stream()
                .findFirst()
                .orElse(new SkippitSettings());
        }
        return skippitSettings;
    }

    @Override
    public SkippitSettings save(SkippitSettings settings) {
        settings = getRepo().save(settings);
        skippitSettings = settings;
        return skippitSettings;
    }
}
