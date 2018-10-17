package com.tnt.skipper.rest.register;

import com.tnt.skipper.model.Status;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.service.auth.LoginService;
import com.tnt.skipper.service.user.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.common.OAuth2AccessToken;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skipper.rest.oauth-url}/confirm")
public class ConfirmRest {

    private UserService userService;
    private LoginService loginService;

    /**
     * Constructor
     *
     * @param userSerivce
     * @param loginService
     */
    @Autowired
    public ConfirmRest(UserService userSerivce, LoginService loginService) {
        this.userService = userSerivce;
        this.loginService = loginService;
    }

    /**
     *Deve
     * @param token
     * @return
     */
    @PutMapping
    public ResponseEntity<?> put(@RequestParam("token") String token) {
        User user = userService.findByConfirmationToken(token);

        // Make user confirmed
        user.setConfirmationToken(null);
        user.setStatus(Status.ACTIVE);
        userService.save(user);

        // Log user after confirmation success
        OAuth2AccessToken jwtToken = loginService.nativeWebLogin(user);

        // Send the response
        return new ResponseEntity(jwtToken, HttpStatus.OK);
    }
}
