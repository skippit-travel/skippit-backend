package com.skippit.security.model;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class AppleDto {
    private List<String> roles;
    @NotBlank
    private String idToken;
    private String firstName;
    private String lastName;
}
