package com.skippit.reference;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record TagResponse(@NotNull Long id, @NotNull String title) {
    public static TagResponse from(Tag tag) {
        return new TagResponse(tag.getId(), tag.getTitle());
    }
}
