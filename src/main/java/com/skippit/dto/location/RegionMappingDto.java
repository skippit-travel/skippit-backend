package com.skippit.dto.location;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.model.product.BookingManagerSource;
import jakarta.validation.constraints.NotNull;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record RegionMappingDto(@NotNull Long externalRegionId, @NotNull BookingManagerSource source) {
}
