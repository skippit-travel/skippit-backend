package com.skippit.security.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class AppleDto {
    private List<String> roles;
    @NotBlank
    private String idToken;
    @Size(max = 255)
    private String firstName;
    @Size(max = 255)
    private String lastName;
}
