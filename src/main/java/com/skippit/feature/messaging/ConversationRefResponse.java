package com.skippit.feature.messaging;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ConversationRefResponse(Long id) {
    public static ConversationRefResponse from(Conversation conversation) {
        if (conversation == null) return null;
        return new ConversationRefResponse(conversation.getId());
    }
}
