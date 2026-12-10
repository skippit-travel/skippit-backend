package com.skippit.security.model.jwt;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import jakarta.validation.constraints.NotNull;

@Setter
@Getter
public class RefreshRequestDto {
    @NotNull
    @JsonProperty("grant_type")
    private String grantType;

    @NotNull
    private String scope;

    @JsonProperty("refresh_token")
    private String refreshToken;
}
