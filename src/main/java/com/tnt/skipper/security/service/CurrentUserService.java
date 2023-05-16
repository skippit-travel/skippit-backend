package com.tnt.skipper.security.service;

import com.tnt.skipper.security.model.AuthUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {

    private final CustomUserDetailsService customUserDetailsService;

    @Autowired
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
