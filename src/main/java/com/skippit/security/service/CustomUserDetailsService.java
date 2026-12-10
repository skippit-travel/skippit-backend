package com.skippit.security.service;

import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.UserNotActivatedException;
import com.skippit.user.User;
import com.skippit.user.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Primary;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Primary
@Service
@Transactional(readOnly = true, propagation = Propagation.REQUIRED)
public class CustomUserDetailsService implements UserDetailsService {
    private final Logger logger = LoggerFactory.getLogger(CustomUserDetailsService.class);

    private final UserService userService;

    public CustomUserDetailsService(UserService userService) {
        this.userService = userService;
    }

    @Override
    @Transactional(readOnly = true)
    public AuthUser loadUserByUsername(final String username) {
        logger.debug("Authenticating {}", username);
        return userService
                .findByEmail(username)
                .map(this::createAuthUser)
                .orElseThrow(() -> new UsernameNotFoundException("User with email " + username + " was not found in the database"));
    }

    public AuthUser loadUserById(Long id) {
        return userService
                .findById(id)
                .map(this::createAuthUser)
                .orElseThrow(() -> new UsernameNotFoundException("User " + id + " was not found in the database"));
    }

    private AuthUser createAuthUser(User user) {
        if (user.isNotActive()) {
            throw new UserNotActivatedException("User " + user.getCredentials().getEmail() + " was not activated");
        }

        return AuthUser.builder()
                .id(user.getId())
                .username(user.getCredentials().getUsername())
                .password(user.getCredentials().getPassword())
                .authorities(user.getAuthorities())
                .build();
    }
}
