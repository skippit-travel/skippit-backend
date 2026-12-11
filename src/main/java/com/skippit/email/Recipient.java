package com.skippit.email;

import java.util.Locale;

public record Recipient(String email, Locale locale) {
    public static Recipient of(String email, String locale) {
        return new Recipient(email, locale == null ? Locale.ENGLISH : Locale.of(locale));
    }
}
