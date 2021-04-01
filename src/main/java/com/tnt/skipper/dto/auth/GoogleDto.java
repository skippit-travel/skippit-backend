package com.tnt.skipper.dto.auth;

import lombok.Data;

import java.util.List;

/**
 * @author TnT
 */
@Data
public class GoogleDto {
    private List<String> roles;
    private String authenticationCode;
}
