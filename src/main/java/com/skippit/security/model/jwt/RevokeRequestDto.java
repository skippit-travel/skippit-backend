package com.skippit.security.model.jwt;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class RevokeRequestDto {
    @NotBlank
    @JsonProperty("refresh_token")
    private String refreshToken;
}
