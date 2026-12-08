package com.skippit.rest.settings;

import com.skippit.service.file.storage.MediaUrls;

import com.skippit.dto.file.ImageDto;
import com.skippit.model.user.User;
import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import com.skippit.service.user.UserService;
import com.skippit.transform.TransformFile;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping(value = "/api/settings/image")
public class UserPhotoRest {
    private final MediaUrls mediaUrls;

    private final UserService userService;

    public UserPhotoRest(UserService userService, MediaUrls mediaUrls) {
        this.mediaUrls = mediaUrls;
        this.userService = userService;
    }

    @GetMapping
    public ImageDto get(@CurrentUser AuthUser authUser) {
        User user = userService.findById(authUser.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        return user.getUserDetails().getPhotos()
                .stream()
                .findFirst()
                .map(mediaItem -> TransformFile.toImage(mediaItem, mediaUrls))
                .orElse(new ImageDto());
    }
}
