package com.skippit.user;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.storage.ImageResponse;
import com.skippit.storage.MediaUrls;
import jakarta.validation.constraints.NotNull;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record UserTeaserResponse(@NotNull Long id, @NotNull String name, ImageResponse photo) {
    public static UserTeaserResponse from(User user, MediaUrls mediaUrls) {
        if (user == null) return null;
        return new UserTeaserResponse(user.getId(), user.getName(), UserPhotoResponse.firstPhoto(user, mediaUrls));
    }
}
