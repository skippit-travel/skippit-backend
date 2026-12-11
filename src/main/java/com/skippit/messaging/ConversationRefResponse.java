package com.skippit.messaging;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ConversationRefResponse(@NotNull Long id) {
    public static ConversationRefResponse from(Conversation conversation) {
        if (conversation == null) return null;
        return new ConversationRefResponse(conversation.getId());
    }
}
