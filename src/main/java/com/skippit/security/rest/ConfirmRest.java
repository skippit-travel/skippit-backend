package com.skippit.security.rest;

import com.skippit.common.Status;
import com.skippit.security.model.AuthenticationError;
import com.skippit.security.model.AuthenticationResponse;
import com.skippit.security.service.AuthenticationService;
import com.skippit.user.User;
import com.skippit.user.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.ZonedDateTime;

@RestController
@RequestMapping(value = "/authentication/confirm")
public class ConfirmRest {
    private final Logger logger = LoggerFactory.getLogger(ConfirmRest.class);

    private final UserService userService;
    private final AuthenticationService authenticationService;

    public ConfirmRest(UserService userService, AuthenticationService authenticationService) {
        this.userService = userService;
        this.authenticationService = authenticationService;
    }

    @PutMapping(params = "token")
    public ResponseEntity<AuthenticationResponse> put(@RequestParam String token, HttpServletRequest request, HttpServletResponse response) {
        User user = userService.findByConfirmationToken(token);
        if ( user == null || user.isNotActive() ) {
            logger.info("Could not find user for a register confirmation token");
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(AuthenticationError.of(AuthenticationError.Response.CONFIRMATION_TOKEN_NOT_FOUND.name()));
        }

        user.setConfirmationToken(null);
        user.setConfirmedEmail(user.getCredentials().getEmail().toLowerCase());
        user.setStatus(Status.ACTIVE);
        user.setLastLogin(ZonedDateTime.now());
        userService.save(user);
        logger.info("User confirmed: {}", user.getCredentials().getEmail());

        return authenticationService.nativeWebLogin(user.getId(), request, response);
    }
}
