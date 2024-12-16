package com.skippit.dto.location;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.model.product.BookingManagerSource;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record LocationMappingDto(Long externalLocationId, BookingManagerSource source) {
}
