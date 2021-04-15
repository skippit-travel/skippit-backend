package com.tnt.skipper.utils;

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
}
