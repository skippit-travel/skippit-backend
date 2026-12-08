package com.skippit.dto.product.crew;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.dto.UserIdPhotoResponse;
import com.skippit.dto.product.ProductTeaserResponse;
import com.skippit.model.product.ProductType;
import com.skippit.model.product.crew.Crew;
import com.skippit.model.product.crew.CrewType;
import com.skippit.service.file.storage.MediaUrls;

import java.time.LocalDateTime;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record CrewTeaserResponse(
        Long id,
        LocalDateTime insertedAt,
        ProductType type,
        UserIdPhotoResponse user,
        String name,
        List<CrewType> types
) implements ProductTeaserResponse {
    public static CrewTeaserResponse from(Crew crew, MediaUrls mediaUrls) {
        return new CrewTeaserResponse(
                crew.getId(),
                crew.getInsertedAt(),
                crew.getDiscriminator(),
                UserIdPhotoResponse.from(crew.getUser(), mediaUrls),
                crew.getUser() != null ? crew.getUser().getName() : null,
                List.copyOf(crew.getTypes())
        );
    }
}
