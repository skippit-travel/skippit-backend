package com.skippit.yacht;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.product.ProductTeaserResponse;
import com.skippit.product.ProductType;
import com.skippit.storage.ImageResponse;

import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record YachtTeaserResponse(
        Long id,
        LocalDateTime insertedAt,
        ProductType type,
        String name,
        ImageResponse image
) implements ProductTeaserResponse {
    public static YachtTeaserResponse from(Yacht yacht) {
        return new YachtTeaserResponse(
                yacht.getId(),
                yacht.getInsertedAt(),
                yacht.getDiscriminator(),
                yacht.getName(),
                ImageResponse.fromNausys(yacht.getMainImage())
        );
    }
}
