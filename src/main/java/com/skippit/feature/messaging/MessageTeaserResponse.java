package com.skippit.feature.messaging;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.ZonedDateTime;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record MessageTeaserResponse(String content, ZonedDateTime insertedAt) {
    public static MessageTeaserResponse from(Message message) {
        if (message == null) return null;
        return new MessageTeaserResponse(message.getContent(), message.getInsertedAt());
    }
}
