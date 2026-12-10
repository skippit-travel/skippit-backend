package com.skippit.messaging;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.ZonedDateTime;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record MessageTeaserResponse(String content, ZonedDateTime insertedAt, Long senderId, MessageStatus status) {
    public static MessageTeaserResponse from(Message message) {
        if (message == null) return null;
        Long senderId = message.getSender() == null ? null : message.getSender().getId();
        return new MessageTeaserResponse(message.getContent(), message.getInsertedAt(), senderId, message.getStatus());
    }
}
