package com.skippit.dto.general;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.model.base.Status;
import com.skippit.model.general.Tag;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record AdminTagResponse(Long id, Status status, String title) {
    public static AdminTagResponse from(Tag tag) {
        return new AdminTagResponse(tag.getId(), tag.getStatus(), tag.getTitle());
    }
}
