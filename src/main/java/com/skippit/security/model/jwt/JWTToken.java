package com.skippit.security.model.jwt;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.skippit.security.model.AuthenticationResponse;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@JsonPropertyOrder({ "scope", "token_type", "access_token", "refresh_token", "id_token" })
public class JWTToken implements AuthenticationResponse {
    @JsonProperty("token_type")
    @NotNull
    private String tokenType;

    private String scope;

    @JsonProperty("access_token")
    @NotNull
    private String accessToken;

    @JsonProperty("refresh_token")
    private String refreshToken;

    @JsonProperty("id_token")
    private IdToken idToken;
}
