package com.skippit.model.newsletter;

public enum NewsletterType {
    LAUNCH(NewsletterType.Values.LAUNCH);

    NewsletterType(String value) {
        if (!this.name().equals(value))
            throw new IllegalArgumentException("Incorrect use of SkipperType");
    }

    public static class Values {
        private Values() {}
        public static final String LAUNCH = "LAUNCH";
    }
}
