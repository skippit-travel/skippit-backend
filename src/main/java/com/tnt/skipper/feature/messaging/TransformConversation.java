package com.tnt.skipper.feature.messaging;

import com.tnt.skipper.transform.TransformOptions;
import com.tnt.skipper.transform.booking.TransformBooking;
import com.tnt.skipper.transform.TransformUser;

public class TransformConversation {

    /**
     * Private constructor to hide the implicit public one
     */
    private TransformConversation() {}

    /**
     * Converts a Conversation object to a ConversationDto object with only the id field populated.
     *
     * @param conversation Conversation
     * @return ConversationDto
     */
    public static ConversationDto toDtoId(Conversation conversation) {
        if (conversation == null) return null;
        return ConversationDto.builder()
                .id(conversation.getId())
                .build();
    }

    /**
     * Converts a Conversation object to a ConversationDto object.
     *
     * @param conversation Conversation
     * @return ConversationDto
     */
    public static ConversationDto toDto(Conversation conversation) {
        if (conversation == null) return null;
        return ConversationDto.builder()
            .id(conversation.getId())
            .updatedAt(conversation.getUpdatedAt())
            .participant1(TransformUser.toDto(conversation.getParticipant1(), TransformOptions.of(TransformUser.TEASER)))
            .participant2(TransformUser.toDto(conversation.getParticipant2(), TransformOptions.of(TransformUser.TEASER)))
            .lastMessage(TransformMessage.toDtoTeaser(conversation.getLastMessage()))
            .booking(TransformBooking.toDto(conversation.getBooking(), false))
            .build();
    }
}
