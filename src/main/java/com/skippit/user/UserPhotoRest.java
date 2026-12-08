package com.skippit.user;

import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import com.skippit.storage.ImageResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping(value = "/api/settings/image")
public class UserPhotoRest {
    private final UserService userService;

    public UserPhotoRest(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ImageResponse get(@CurrentUser AuthUser authUser) {
        return userService.findPhoto(authUser.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
