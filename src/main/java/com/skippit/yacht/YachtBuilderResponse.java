package com.skippit.yacht;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record YachtBuilderResponse(Long id, String name) {
    public static YachtBuilderResponse from(YachtBuilder builder) {
        return new YachtBuilderResponse(builder.getId(), builder.getName());
    }
}
