package com.skippit.user;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.storage.ImageResponse;
import com.skippit.storage.MediaUrls;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record UserIdPhotoResponse(Long id, ImageResponse photo) {
    public static UserIdPhotoResponse from(User user, MediaUrls mediaUrls) {
        if (user == null) return null;
        return new UserIdPhotoResponse(user.getId(), UserPhotoResponse.firstPhoto(user, mediaUrls));
    }
}
