package com.skippit.security.service;

import com.skippit.security.model.AuthUser;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {
    private final CustomUserDetailsService customUserDetailsService;

    public CurrentUserService(CustomUserDetailsService customUserDetailsService) {
        this.customUserDetailsService = customUserDetailsService;
    }

    public AuthUser getAuthUser(String user) {
        return null;
    }

    public AuthUser getAuthUser(Jwt jwt) {
        return customUserDetailsService.loadUserById(Long.valueOf(jwt.getId()));
    }
}
