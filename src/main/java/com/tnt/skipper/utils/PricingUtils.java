package com.tnt.skipper.utils;

import com.tnt.skipper.model.availability.AvailabilityPeriod;

import java.time.LocalDate;
import java.util.List;

/**
 * @author TnT
 */
public class PricingUtils {

	/**
	 * Private constructor to hide the public implicit one
	 */
	private PricingUtils() {}

	public static Long calculateCommission(Long cost) {
		return cost * 10 / 100;
	}

	public static Long calculateVat(Long cost) {
		return cost * 24 / 100;
	}

    public static Long calculatePriceForDates(List<LocalDate> dates, List<AvailabilityPeriod> availabilities) {
        return dates.stream()
                .flatMap(date -> availabilities.stream()
                        .filter(av -> av.getDates().contains(date))
                        .findFirst()
                        .stream()
                )
                .map(AvailabilityPeriod::getAmount)
                .reduce(0L, Long::sum);
    }
}
