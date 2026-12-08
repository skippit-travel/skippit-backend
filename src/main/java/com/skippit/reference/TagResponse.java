package com.skippit.reference;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record TagResponse(Long id, String title) {
    public static TagResponse from(Tag tag) {
        return new TagResponse(tag.getId(), tag.getTitle());
    }
}
