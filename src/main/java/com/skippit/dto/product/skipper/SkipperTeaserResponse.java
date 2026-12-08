package com.skippit.dto.product.skipper;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.dto.UserIdPhotoResponse;
import com.skippit.dto.product.ProductTeaserResponse;
import com.skippit.model.product.ProductType;
import com.skippit.model.product.skipper.Skipper;
import com.skippit.model.product.skipper.SkipperType;
import com.skippit.service.file.storage.MediaUrls;

import java.time.LocalDateTime;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record SkipperTeaserResponse(
        Long id,
        LocalDateTime insertedAt,
        ProductType type,
        UserIdPhotoResponse user,
        String name,
        List<SkipperType> types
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
