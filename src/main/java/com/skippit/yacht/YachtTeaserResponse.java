package com.skippit.yacht;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.product.ProductTeaserResponse;
import com.skippit.product.ProductType;
import com.skippit.storage.ImageResponse;
import com.skippit.storage.MediaUrls;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record YachtTeaserResponse(
        @NotNull Long id,
        @NotNull LocalDateTime insertedAt,
        @NotNull ProductType type,
        @NotNull String name,
        @NotNull ImageResponse image
) implements ProductTeaserResponse {
    public static YachtTeaserResponse from(Yacht yacht, MediaUrls mediaUrls) {
        return new YachtTeaserResponse(
                yacht.getId(),
                yacht.getInsertedAt(),
                yacht.getDiscriminator(),
                yacht.getName(),
                YachtPhotos.main(yacht, mediaUrls)
        );
    }
}
