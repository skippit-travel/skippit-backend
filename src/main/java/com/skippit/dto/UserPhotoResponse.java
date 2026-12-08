package com.skippit.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.dto.file.ImageResponse;
import com.skippit.model.user.User;
import com.skippit.service.file.storage.MediaUrls;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record UserPhotoResponse(ImageResponse photo) {
    public static UserPhotoResponse from(User user, MediaUrls mediaUrls) {
        if (user == null) return null;
        return new UserPhotoResponse(firstPhoto(user, mediaUrls));
    }

    static ImageResponse firstPhoto(User user, MediaUrls mediaUrls) {
        return ImageResponse.from(user.getUserDetails().getPhotos().stream().findFirst().orElse(null), mediaUrls);
    }
}
