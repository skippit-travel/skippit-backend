package com.tnt.skipper.model.account.business;

/**
 *
 * @author TnT
 *
 */
public enum AccountType {

	SKIPPER(Values.SKIPPER),
	DECKHAND(Values.DECKHAND),
	HOSTESS(Values.HOSTESS);

	AccountType(String value) {
		// force equality between name of enum instance, and value of constant
		if (!this.name().equals(value))
			throw new IllegalArgumentException("Incorrect use of BusinessAccountType");
	}

	public static class Values {
		private Values() {} // Private constructor to hide the public implicit one
		public static final String SKIPPER = "SKIPPER";
		public static final String DECKHAND = "DECKHAND";
		public static final String HOSTESS = "HOSTESS";
	}
}
