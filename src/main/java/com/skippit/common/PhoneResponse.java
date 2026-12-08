package com.skippit.common;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record PhoneResponse(String dialCode, String rawValue, String value) {
    public static PhoneResponse from(Phone phone) {
        if (phone == null) return null;
        return new PhoneResponse(phone.getDialCode(), phone.getRawValue(), phone.getValue());
    }
}
