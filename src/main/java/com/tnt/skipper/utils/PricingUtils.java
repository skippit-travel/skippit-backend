package com.tnt.skipper.utils;

import com.tnt.skipper.model.availability.AvailabilityDate;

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

    public static Integer calculateDiscount(Integer cost, Integer discount) {
        if (discount == null || discount == 0) return cost;
        var discountAmount = cost * discount / 100;
        return cost - discountAmount;
    }

	public static Integer calculateCommission(Integer cost) {
		return cost * 10 / 100;
	}

	public static Integer calculateVat(Integer cost) {
		return cost * 24 / 100;
	}

    public static Integer calculatePriceForDates(List<LocalDate> dates, List<AvailabilityDate> availabilities) {
        return availabilities
                .stream()
                .filter(av -> dates.contains(av.getDate()))
                .map(AvailabilityDate::getAmount)
                .reduce(0, Integer::sum);
    }
}
