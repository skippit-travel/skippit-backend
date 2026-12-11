package com.skippit.skipper;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.product.ProductTeaserResponse;
import com.skippit.product.ProductType;
import com.skippit.storage.MediaUrls;
import com.skippit.user.UserIdPhotoResponse;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record SkipperTeaserResponse(
        @NotNull Long id,
        @NotNull LocalDateTime insertedAt,
        @NotNull ProductType type,
        @NotNull UserIdPhotoResponse user,
        @NotNull String name,
        List<CrewType> types
) implements ProductTeaserResponse {
    public static SkipperTeaserResponse from(Skipper skipper, MediaUrls mediaUrls) {
        return new SkipperTeaserResponse(
                skipper.getId(),
                skipper.getInsertedAt(),
                skipper.getDiscriminator(),
                UserIdPhotoResponse.from(skipper.getUser(), mediaUrls),
                skipper.getUser() != null ? skipper.getUser().getName() : null,
                List.copyOf(skipper.getTypes())
        );
    }
}
