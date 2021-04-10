package com.tnt.skipper.rest.register;

import com.tnt.skipper.dto.validation.ValidationErrorDto;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.service.auth.LoginService;
import com.tnt.skipper.service.message.ErrorMessageService;
import com.tnt.skipper.service.user.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.common.OAuth2AccessToken;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.time.ZonedDateTime;
import java.util.Collections;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skippit.rest.oauth-url}/confirm")
public class ConfirmRest {
    private final Logger logger = LoggerFactory.getLogger(ConfirmRest.class);

    private final UserService userService;
    private final LoginService loginService;
    private final ErrorMessageService errorMsgService;

    /**
     * Constructor
     *
     * @param userService UserService
     * @param loginService LoginService
     * @param errorMsgService ErrorMessageService
     */
    @Autowired
    public ConfirmRest(UserService userService, LoginService loginService, ErrorMessageService errorMsgService) {
        this.userService = userService;
        this.loginService = loginService;
        this.errorMsgService = errorMsgService;
    }

    /**
     * Confirmation actions
     *
     * @param token Confirmation token
     * @param response The http response where to set the refresh token cookie
     * @return The response
     */
    @PutMapping
    public ResponseEntity<Object> put(@RequestBody String token, HttpServletResponse response) {
        logger.info("Confirm register request with token: {}", token);

        User user = userService.findByConfirmationToken(token);
        if ( user == null ) {
            logger.info("Could not find user with register confirmation token: {}", token);
            ValidationErrorDto veDto = new ValidationErrorDto(Collections.singletonList(errorMsgService.getError("error.not-found")));
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(veDto);
        }

        // Make user confirmed
        user.setConfirmationToken(null);
        user.setStatus(Status.ACTIVE);
        user.setLastLogin(ZonedDateTime.now());
        userService.save(user);
        logger.info("User confirmed: {}", user.getCredentials().getEmail());

        // Log user after confirmation success
        OAuth2AccessToken jwtToken = loginService.nativeWebLogin(user, response);
        logger.info("User: {} logged in after confirmation with jwt: {}", user.getCredentials().getEmail(), jwtToken);

        // Send the response
        return ResponseEntity.ok(jwtToken);
    }
}
