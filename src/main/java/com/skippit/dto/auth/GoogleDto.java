package com.skippit.dto.auth;

import lombok.Data;

import java.util.List;

@Data
public class GoogleDto {
    private List<String> roles;
    private String authenticationCode;
}
