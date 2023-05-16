package com.tnt.skipper.rest.register;

import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.security.model.AuthenticationError;
import com.tnt.skipper.security.model.AuthenticationResponse;
import com.tnt.skipper.security.service.AuthenticationService;
import com.tnt.skipper.service.user.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletResponse;
import java.time.ZonedDateTime;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skippit.rest.authentication-url}/confirm")
public class ConfirmRest {
    private final Logger logger = LoggerFactory.getLogger(ConfirmRest.class);

    private final UserService userService;
    private final AuthenticationService authenticationService;

    /**
     * Constructor
     *
     * @param userService UserService
     * @param authenticationService AuthenticationService
     */
    @Autowired
    public ConfirmRest(UserService userService, AuthenticationService authenticationService) {
        this.userService = userService;
        this.authenticationService = authenticationService;
    }

    /**
     * Confirmation actions
     *
     * @param token Confirmation token
     * @param response The http response where to set the refresh token cookie
     * @return The response
     */
    @PutMapping(params = "token")
    public ResponseEntity<AuthenticationResponse> put(@RequestParam String token, HttpServletResponse response) {
        logger.info("Confirm register request with token: {}", token);

        User user = userService.findByConfirmationToken(token);
        if ( user == null ) {
            logger.info("Could not find user with register confirmation token: {}", token);
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(AuthenticationError.of(AuthenticationError.Response.CONFIRMATION_TOKEN_NOT_FOUND.name()));
        }

        // Make user confirmed
        user.setConfirmationToken(null);
        user.setStatus(Status.ACTIVE);
        user.setLastLogin(ZonedDateTime.now());
        userService.save(user);
        logger.info("User confirmed: {}", user.getCredentials().getEmail());

        // Send the response
        return authenticationService.nativeWebLogin(user, response);
    }
}
