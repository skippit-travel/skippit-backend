package com.skippit.user;

import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(value = "/api/users")
public class UserRest {
    private final UserService userService;
    private final UserFacade userFacade;

    public UserRest(UserService userService, UserFacade userFacade) {
        this.userService = userService;
        this.userFacade = userFacade;
    }

    @GetMapping
    public List<UserResponse> get() {
        return userService.findAllResponses();
    }

    @DeleteMapping
    public void delete(@CurrentUser AuthUser user) {
        userFacade.delete(user.getId());
    }
}
