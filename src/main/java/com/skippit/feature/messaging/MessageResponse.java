package com.skippit.feature.messaging;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.dto.UserTeaserResponse;
import com.skippit.service.file.storage.MediaUrls;

import java.time.ZonedDateTime;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record MessageResponse(
        Long id,
        Long conversationId,
        String uuid,
        String content,
        UserTeaserResponse sender,
        MessageStatus status,
        ZonedDateTime insertedAt
) {
    public static MessageResponse from(Message message, MediaUrls mediaUrls) {
        if (message == null) return null;
        return new MessageResponse(
                message.getId(),
                message.getConversation().getId(),
                null,
                message.getContent(),
                UserTeaserResponse.from(message.getSender(), mediaUrls),
                message.getStatus(),
                message.getInsertedAt()
        );
    }

    public MessageResponse withUuid(String uuid) {
        return new MessageResponse(id, conversationId, uuid, content, sender, status, insertedAt);
    }
}
