package com.skippit.feature.messaging;

import com.skippit.service.file.storage.MediaUrls;

import com.skippit.transform.TransformOptions;
import com.skippit.transform.TransformUser;

public class TransformMessage {

    /**
     * Private constructor to hide the implicit public one
     */
    private TransformMessage() {}

    public static MessageDto toDto(Message message, MediaUrls mediaUrls) {
        if (message == null) {
            return null;
        }
        return MessageDto.builder()
            .id(message.getId())
            .conversationId(message.getConversation().getId())
            .sender(TransformUser.toDto(message.getSender(), TransformOptions.of(TransformUser.TEASER), mediaUrls))
            .content(message.getContent())
            .status(message.getStatus())
            .insertedAt(message.getInsertedAt())
            .build();
    }

    public static MessageDto toDtoTeaser(Message message) {
        if (message == null) {
            return null;
        }
        return MessageDto.builder()
            .content(message.getContent())
            .insertedAt(message.getInsertedAt())
            .build();
    }
}
