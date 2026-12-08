package com.skippit.feature.messaging;

import com.skippit.service.file.storage.MediaUrls;

import com.skippit.transform.TransformOptions;
import com.skippit.transform.booking.TransformBooking;
import com.skippit.transform.TransformUser;

public class TransformConversation {
    private TransformConversation() {}

    public static ConversationDto toDtoId(Conversation conversation) {
        if (conversation == null) return null;
        return ConversationDto.builder()
                .id(conversation.getId())
                .build();
    }

    public static ConversationDto toDto(Conversation conversation, MediaUrls mediaUrls) {
        if (conversation == null) return null;
        return ConversationDto.builder()
            .id(conversation.getId())
            .updatedAt(conversation.getUpdatedAt())
            .participant1(TransformUser.toDto(conversation.getParticipant1(), TransformOptions.of(TransformUser.TEASER), mediaUrls))
            .participant2(TransformUser.toDto(conversation.getParticipant2(), TransformOptions.of(TransformUser.TEASER), mediaUrls))
            .lastMessage(TransformMessage.toDtoTeaser(conversation.getLastMessage()))
            .booking(TransformBooking.toDto(conversation.getBooking(), false, mediaUrls))
            .build();
    }
}
