package com.tnt.skipper.service.admin;

import com.tnt.skipper.model.admin.CommissionType;
import com.tnt.skipper.model.admin.SkippitSettings;
import com.tnt.skipper.repository.admin.SkippitSettingsRepository;
import com.tnt.skipper.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service(SkippitSettingsService.SPRING_KEY)
public class SkippitSettingsService extends AbstractService<SkippitSettings, SkippitSettingsRepository> {
    public static final String SPRING_KEY = "com.tnt.skipper.service.admin.SkippitSettingsService";

    // Settings cache
    private SkippitSettings skippitSettings;

    /**
     * Constructor
     *
     * @param repo SkippitSettingsRepository
     */
    @Autowired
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

    /**
     * Calculates the VAT based on the cost and VAT percentage from the settings.
     *
     * @param cost The cost of the product.
     * @return Integer
     */
    public Integer calculateVat(Integer cost) {
        return cost * settings().getVat() / 100;
    }

    /**
     * Calculates the commission based on the cost and commission type from the settings.
     *
     * @param cost The cost of the product
     * @return Integer
     */
    public Integer calculateCommission(Integer cost) {
        if (CommissionType.FIXED.equals(settings().getCommissionType())) {
            return settings().getCommission();
        }
        if (CommissionType.PERCENTAGE.equals(settings().getCommissionType())) {
            return cost *  settings().getCommission() / 100;
        }
        return 0;
    }

    /**
     * Determines if a given booking date falls within the high season.
     *
     * @param bookingDate the date of the booking
     * @return boolean
     */
    public boolean isHighSeason(LocalDate bookingDate) {
        return (
            bookingDate.isEqual(settings().getHighSeasonDateFrom()) ||
            bookingDate.isEqual(settings().getHighSeasonDateTo()) ||
            (bookingDate.isAfter(settings().getHighSeasonDateFrom()) && bookingDate.isBefore(settings().getHighSeasonDateTo()))
        );
    }

    /**
     * Calculates the full refund date for a booking based on the booking date.
     *
     * @param bookingDate the date of the booking
     * @return LocalDate
     */
    public LocalDate calculateFullRefundDate(LocalDate bookingDate) {
        return bookingDate.minusDays(
            isHighSeason(bookingDate)
                ? settings().getHighSeasonFullRefundDays()
                : settings().getLowSeasonFullRefundDays()
        );
    }

    /**
     * Calculates the partial refund date for a booking based on the booking date.
     *
     * @param bookingDate the date of the booking
     * @return LocalDate
     */
    public LocalDate calculatePartialRefundDate(LocalDate bookingDate) {
        return bookingDate.minusDays(
            isHighSeason(bookingDate)
                ? settings().getHighSeasonPartialRefundDays()
                : settings().getLowSeasonPartialRefundDays()
        );
    }
}
