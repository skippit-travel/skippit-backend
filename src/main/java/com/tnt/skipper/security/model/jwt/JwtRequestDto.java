package com.tnt.skipper.security.model.jwt;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Setter
@Getter
public class JwtRequestDto {

    @NotNull
    @JsonProperty("grant_type")
    private String grantType;

    @NotNull
    @Size(min = 1, max = 50)
    private String username;

    @NotNull
    @Size(min = 4, max = 100)
    private String password;

    private String scope;
//    private List<String> scope = List.of("token");
}
