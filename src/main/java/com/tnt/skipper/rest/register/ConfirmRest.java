package com.tnt.skipper.rest.register;

import com.tnt.skipper.model.Status;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.service.user.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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

    /**
     * Constructor
     *
     * @param userSerivce
     */
    @Autowired
    public ConfirmRest(UserService userSerivce) {
        this.userService = userSerivce;
    }

    @PutMapping
    public ResponseEntity<?> put(@RequestParam("token") String token) {
        User user = userService.findByConfirmationToken(token);

        user.setConfirmationToken(null);
        user.setStatus(Status.ACTIVE);
        userService.save(user);

        return new ResponseEntity(HttpStatus.OK);
    }
}
