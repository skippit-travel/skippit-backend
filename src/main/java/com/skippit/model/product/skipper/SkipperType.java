package com.skippit.model.product.skipper;

public enum SkipperType {
    SKIPPER(Values.SKIPPER),
    DECKHAND(Values.DECKHAND),
    HOSTESS(Values.HOSTESS),
    COOK(Values.COOK),
    CLIENT(Values.CLIENT),
    OTHER(Values.OTHER);

    SkipperType(String value) {
        if (!this.name().equals(value))
            throw new IllegalArgumentException("Incorrect use of SkipperType");
    }

    public static class Values {
        private Values() {}
        public static final String SKIPPER = "SKIPPER";
        public static final String DECKHAND = "DECKHAND";
        public static final String HOSTESS = "HOSTESS";
        public static final String COOK = "COOK";
        public static final String CLIENT = "CLIENT";
        public static final String OTHER = "OTHER";
    }
}
