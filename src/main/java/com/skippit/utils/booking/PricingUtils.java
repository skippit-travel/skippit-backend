package com.skippit.utils.booking;

import com.skippit.model.availability.AvailabilityDate;
import com.skippit.service.admin.SkippitSettingsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

/**
 * @author TnT
 */
@Service(PricingUtils.SPRING_KEY)
public class PricingUtils {
    public static final String SPRING_KEY = "com.skippit.utils.booking.PricingUtils";

    public static SkippitSettingsService skippitSettingsService;

	/**
	 * Private constructor to hide the public implicit one
	 */
    @Autowired
	private PricingUtils(SkippitSettingsService skippitSettingsService) {
        PricingUtils.skippitSettingsService = skippitSettingsService;
    }

    public static Integer calculateDiscount(Integer cost, Integer discount) {
        if (discount == null || discount == 0) return cost;
        var discountAmount = cost * discount / 100;
        return cost - discountAmount;
    }

    public static Integer calculateVat(Integer cost) {
        return skippitSettingsService.calculateVat(cost);
    }

	public static Integer calculateCommission(Integer cost) {
		return skippitSettingsService.calculateCommission(cost);
	}

    public static Integer calculatePriceForDates(List<LocalDate> dates, List<AvailabilityDate> availabilities) {
        return availabilities
                .stream()
                .filter(av -> dates.contains(av.getDate()))
                .map(AvailabilityDate::getAmount)
                .reduce(0, Integer::sum);
    }
}
