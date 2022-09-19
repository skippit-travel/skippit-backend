package com.tnt.skipper.model.account;

/**
 *
 * @author TnT
 *
 */
public enum AccountType {

	SKIPPER(Values.SKIPPER),
	DECKHAND(Values.DECKHAND),
	HOSTESS(Values.HOSTESS),
	COOK(Values.COOK),
	CLIENT(Values.CLIENT),
	OTHER(Values.OTHER);

	AccountType(String value) {
		// force equality between name of enum instance, and value of constant
		if (!this.name().equals(value))
			throw new IllegalArgumentException("Incorrect use of AccountType");
	}

	public static class Values {
		private Values() {} // Private constructor to hide the public implicit one
		public static final String SKIPPER = "SKIPPER";
		public static final String DECKHAND = "DECKHAND";
		public static final String HOSTESS = "HOSTESS";
		public static final String COOK = "COOK";
		public static final String CLIENT = "CLIENT";
		public static final String OTHER = "OTHER";
	}
}
