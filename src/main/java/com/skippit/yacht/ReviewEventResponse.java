package com.skippit.yacht;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ReviewEventResponse(@NotNull ReviewAction action, @NotNull String actor, @NotNull LocalDateTime at, String reason) {
    public static ReviewEventResponse from(ReviewEvent event) {
        return new ReviewEventResponse(event.getAction(), event.getActor().getName(true), event.getAt(), event.getReason());
    }
}
