package com.skippit.dto.location;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.model.product.BookingManagerSource;
import jakarta.validation.constraints.NotNull;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record LocationMappingDto(
        @NotNull(message = "location.nausysLocationMapping.externalLocationId.null") Long externalLocationId,
        @NotNull(message = "location.nausysLocationMapping.source.null") BookingManagerSource source
) {
}
