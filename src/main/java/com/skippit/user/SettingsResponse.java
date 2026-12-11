package com.skippit.user;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record SettingsResponse(
        String email,
        String firstName,
        String lastName,
        LocalDate passwordLastChanged,
        boolean hasPassword
) {
    public static SettingsResponse from(User user) {
        return new SettingsResponse(
                user.getCredentials().getEmail(),
                user.getUserDetails().getFirstName(),
                user.getUserDetails().getLastName(),
                user.getPasswordLastChanged(),
                user.getCredentials().hasPassword()
        );
    }
}
