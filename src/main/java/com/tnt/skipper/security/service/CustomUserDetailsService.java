package com.tnt.skipper.security.service;

import com.tnt.skipper.model.user.User;
import com.tnt.skipper.security.utils.UserNotActivatedException;
import com.tnt.skipper.security.model.AuthUser;
import com.tnt.skipper.service.user.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Authenticate a user from the database.
 */
@Primary
@Service
@Transactional(readOnly = true, propagation = Propagation.REQUIRED)
public class CustomUserDetailsService implements UserDetailsService {
    private final Logger logger = LoggerFactory.getLogger(CustomUserDetailsService.class);

    private final UserService userService;

    /**
     * Constructor
     *
     * @param userService UserService
     */
    @Autowired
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

    /**
     * Create AuthUser from User
     *
     * @param user User
     * @return AuthUser
     */
    private AuthUser createAuthUser(User user) {
        if (user.isNotActive()) {
            throw new UserNotActivatedException("User " + user.getCredentials().getEmail() + " was not activated");
        }

        return AuthUser.builder()
                .id(user.getId())
                .username(user.getCredentials().getEmail())
                .password(user.getCredentials().getPassword())
                .authorities(user.getAuthorities())
                .build();
    }
}