package com.tnt.skipper.feature.messaging;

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
            .participant1(TransformUser.toDtoMin(conversation.getParticipant1()))
            .participant2(TransformUser.toDtoMin(conversation.getParticipant2()))
            .updatedAt(conversation.getUpdatedAt())
            .build();
    }
}
