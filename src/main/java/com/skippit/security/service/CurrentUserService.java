package com.skippit.security.service;

import com.skippit.security.model.AuthUser;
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

    public AuthUser getAuthUser(AuthUser user) {
        return customUserDetailsService.loadUserByUsername(user.getUsername());
    }
}
