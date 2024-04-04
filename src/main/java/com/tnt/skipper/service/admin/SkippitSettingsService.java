package com.tnt.skipper.service.admin;

import com.tnt.skipper.model.admin.CommissionType;
import com.tnt.skipper.model.admin.SkippitSettings;
import com.tnt.skipper.repository.admin.SkippitSettingsRepository;
import com.tnt.skipper.service.AbstractService;
import org.springframework.stereotype.Service;

@Service(SkippitSettingsService.SPRING_KEY)
public class SkippitSettingsService extends AbstractService<SkippitSettings, SkippitSettingsRepository> {
    public static final String SPRING_KEY = "com.tnt.skipper.service.admin.SkippitSettingsService";

    private SkippitSettings skippitSettings;

    /**
     * Constructor
     *
     * @param repo Entity repository extending AbstractRepository
     */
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

    public Integer calculateVat(Integer cost) {
        return cost * settings().getVat() / 100;
    }

    public Integer calculateCommission(Integer cost) {
        if (CommissionType.FIXED.equals(settings().getCommissionType())) {
            return settings().getCommission();
        }
        if (CommissionType.PERCENTAGE.equals(settings().getCommissionType())) {
            return cost *  settings().getCommission() / 100;
        }
        return 0;
    }
}
