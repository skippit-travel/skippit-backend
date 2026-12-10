package com.skippit.security.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthenticationError implements AuthenticationResponse, Serializable {
    @Getter
    private String error;

    public static AuthenticationError of(String error) {
        return AuthenticationError
                .builder()
                .error(error)
                .build();
    }

    public enum Response {
        REGISTRATION_EMAIL_CONFLICT,
        CONFIRMATION_TOKEN_NOT_FOUND,
        REFRESH_TOKEN_EXPIRED,
        REFRESH_TOKEN_NOT_FOUND,
        REFRESH_TOKEN_COOKIE_NOT_PRESENT,
        REFRESH_TOKEN_NOT_PRESENT,
    }
}
