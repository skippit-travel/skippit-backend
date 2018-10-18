package com.tnt.skipper.rest.register;

import com.tnt.skipper.dto.validation.ValidationErrorDto;
import com.tnt.skipper.model.Status;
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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skipper.rest.oauth-url}/confirm")
public class ConfirmRest {

    private Logger logger = LoggerFactory.getLogger(ConfirmRest.class);

    private UserService userService;
    private LoginService loginService;
    private ErrorMessageService errorMsgService;

    /**
     * Constructor
     *
     * @param userSerivce
     * @param loginService
     */
    @Autowired
    public ConfirmRest(UserService userSerivce, LoginService loginService, ErrorMessageService errorMsgService) {
        this.userService = userSerivce;
        this.loginService = loginService;
        this.errorMsgService = errorMsgService;
    }

    /**
     *Deve
     * @param token
     * @return
     */
    @PutMapping
    public ResponseEntity<?> put(@RequestParam("token") String token) {
        logger.info("Confirm register request with token: " + token);

        User user = userService.findByConfirmationToken(token);
        if ( user == null ) {
            logger.info("Could not find user with register confirmation token: " + token);
            ValidationErrorDto veDto = new ValidationErrorDto(Collections.singletonList(errorMsgService.getError("error.not-found")));
            return new ResponseEntity(veDto, HttpStatus.CONFLICT);
        }

        // Make user confirmed
        user.setConfirmationToken(null);
        user.setStatus(Status.ACTIVE);
        userService.save(user);
        logger.info("User confirmed: " + user.getEmail());

        // Log user after confirmation success
        OAuth2AccessToken jwtToken = loginService.nativeWebLogin(user);
        logger.info("User: " + user.getEmail() + " logged in after confirmation with jwt: " + jwtToken);

        // Send the response
        return new ResponseEntity(jwtToken, HttpStatus.OK);
    }
}
