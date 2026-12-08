package com.skippit.rest.user;

import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import com.skippit.dto.UserResponse;
import com.skippit.service.product.skipper.SkipperService;
import com.skippit.service.user.UserService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(value = "/api/users")
public class UserRest {
    private final UserService userService;
    private final SkipperService crewService;

    public UserRest(UserService userService, SkipperService crewService) {
        this.userService = userService;
        this.crewService = crewService;
    }

    @GetMapping
    public List<UserResponse> get() {
        return userService.findAllResponses();
    }

    @DeleteMapping
    public void delete(@CurrentUser AuthUser user) {
        crewService.deleteAllForUser(user.getId());
        userService.softDelete(user.getId());
    }
}
