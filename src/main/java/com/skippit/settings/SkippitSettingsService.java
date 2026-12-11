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
            skippitSettings = findStored();
        }
        return skippitSettings;
    }

    public void update(SkippitSettingsDto dto) {
        SkippitSettings settings = findStored();
        TransformSkippitSettings.copyFromDto(settings, dto);
        save(settings);
    }

    private SkippitSettings findStored() {
        return repo
            .findAll()
            .stream()
            .findFirst()
            .orElseGet(SkippitSettings::new);
    }

    @Override
    public SkippitSettings save(SkippitSettings settings) {
        settings = repo.save(settings);
        skippitSettings = settings;
        return skippitSettings;
    }
}
