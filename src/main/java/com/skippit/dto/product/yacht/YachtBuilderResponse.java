package com.skippit.dto.product.yacht;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.model.product.yacht.YachtBuilder;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record YachtBuilderResponse(Long id, String name) {
    public static YachtBuilderResponse from(YachtBuilder builder) {
        return new YachtBuilderResponse(builder.getId(), builder.getName());
    }
}
