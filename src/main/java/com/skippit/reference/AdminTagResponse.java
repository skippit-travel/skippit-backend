package com.skippit.reference;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.common.Status;
import jakarta.validation.constraints.NotNull;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record AdminTagResponse(@NotNull Long id, @NotNull Status status, @NotNull String title) {
    public static AdminTagResponse from(Tag tag) {
        return new AdminTagResponse(tag.getId(), tag.getStatus(), tag.getTitle());
    }
}
