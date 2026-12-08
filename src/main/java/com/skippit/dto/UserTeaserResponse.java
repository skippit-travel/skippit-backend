package com.skippit.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.dto.file.ImageResponse;
import com.skippit.model.user.User;
import com.skippit.service.file.storage.MediaUrls;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record UserTeaserResponse(Long id, String name, ImageResponse photo) {
    public static UserTeaserResponse from(User user, MediaUrls mediaUrls) {
        if (user == null) return null;
        return new UserTeaserResponse(user.getId(), user.getName(), UserPhotoResponse.firstPhoto(user, mediaUrls));
    }
}
