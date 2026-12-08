package com.skippit.user;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.storage.ImageResponse;
import com.skippit.storage.MediaUrls;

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
