package com.skippit.reference;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.common.Status;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record AdminTagResponse(Long id, Status status, String title) {
    public static AdminTagResponse from(Tag tag) {
        return new AdminTagResponse(tag.getId(), tag.getStatus(), tag.getTitle());
    }
}
