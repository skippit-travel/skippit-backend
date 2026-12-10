package com.skippit.security.model;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class IdTokenDto {
    private List<String> roles;
    @NotBlank
    private String idToken;
}
