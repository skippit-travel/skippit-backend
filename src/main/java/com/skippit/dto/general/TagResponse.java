package com.skippit.dto.general;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.model.general.Tag;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record TagResponse(Long id, String title) {
    public static TagResponse from(Tag tag) {
        return new TagResponse(tag.getId(), tag.getTitle());
    }
}
