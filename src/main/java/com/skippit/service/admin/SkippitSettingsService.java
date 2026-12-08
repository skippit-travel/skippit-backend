package com.skippit.service.admin;

import com.skippit.model.admin.CommissionType;
import com.skippit.model.admin.SkippitSettings;
import com.skippit.repository.admin.SkippitSettingsRepository;
import com.skippit.service.AbstractService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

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

    public boolean isHighSeason(LocalDate bookingDate) {
        return (
            bookingDate.isEqual(settings().getHighSeasonDateFrom()) ||
            bookingDate.isEqual(settings().getHighSeasonDateTo()) ||
            (bookingDate.isAfter(settings().getHighSeasonDateFrom()) && bookingDate.isBefore(settings().getHighSeasonDateTo()))
        );
    }

    public LocalDate calculateFullRefundDate(LocalDate bookingDate) {
        return bookingDate.minusDays(
            isHighSeason(bookingDate)
                ? settings().getHighSeasonFullRefundDays()
                : settings().getLowSeasonFullRefundDays()
        );
    }

    public LocalDate calculatePartialRefundDate(LocalDate bookingDate) {
        return bookingDate.minusDays(
            isHighSeason(bookingDate)
                ? settings().getHighSeasonPartialRefundDays()
                : settings().getLowSeasonPartialRefundDays()
        );
    }
}
