package com.skippit.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.dto.file.ImageResponse;
import com.skippit.model.user.User;
import com.skippit.service.file.storage.MediaUrls;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record UserIdPhotoResponse(Long id, ImageResponse photo) {
    public static UserIdPhotoResponse from(User user, MediaUrls mediaUrls) {
        if (user == null) return null;
        return new UserIdPhotoResponse(user.getId(), UserPhotoResponse.firstPhoto(user, mediaUrls));
    }
}
