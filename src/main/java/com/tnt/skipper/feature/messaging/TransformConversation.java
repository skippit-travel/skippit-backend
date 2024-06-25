package com.tnt.skipper.feature.messaging;

import com.tnt.skipper.transform.TransformBooking;
import com.tnt.skipper.transform.TransformUser;

public class TransformConversation {

    /**
     * Private constructor to hide the implicit public one
     */
    private TransformConversation() {}

    public static ConversationDto toDto(Conversation conversation) {
        if (conversation == null) {
            return null;
        }
        return ConversationDto.builder()
            .id(conversation.getId())
            .updatedAt(conversation.getUpdatedAt())
            .participant1(TransformUser.toDtoTeaser(conversation.getParticipant1()))
            .participant2(TransformUser.toDtoTeaser(conversation.getParticipant2()))
            .lastMessage(TransformMessage.toDtoTeaser(conversation.getLastMessage()))
            .booking(TransformBooking.toDto(conversation.getBooking(), false))
            .build();
    }
}
