package com.tnt.skipper.model.newsletter;

/**
 *
 * @author TnT
 *
 */
public enum NewsletterType {
	LAUNCH(NewsletterType.Values.LAUNCH);

	NewsletterType(String value) {
		// force equality between name of enum instance, and value of constant
		if (!this.name().equals(value))
			throw new IllegalArgumentException("Incorrect use of AccountType");
	}

	public static class Values {
		private Values() {} // Private constructor to hide the public implicit one
		public static final String LAUNCH = "LAUNCH";
	}
}
