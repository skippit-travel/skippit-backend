package com.skippit.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.model.user.User;

import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record SettingsResponse(String email, String firstName, String lastName, LocalDate passwordLastChanged) {
    public static SettingsResponse from(User user) {
        return new SettingsResponse(
                user.getCredentials().getEmail(),
                user.getUserDetails().getFirstName(),
                user.getUserDetails().getLastName(),
                user.getPasswordLastChanged()
        );
    }
}
