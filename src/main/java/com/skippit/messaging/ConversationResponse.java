package com.skippit.messaging;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.booking.ConversationBookingResponse;
import com.skippit.storage.MediaUrls;
import com.skippit.user.UserTeaserResponse;

import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ConversationResponse(
        Long id,
        UserTeaserResponse participant1,
        UserTeaserResponse participant2,
        MessageTeaserResponse lastMessage,
        LocalDateTime updatedAt,
        ConversationBookingResponse booking
) {
    public static ConversationResponse from(Conversation conversation, MediaUrls mediaUrls) {
        if (conversation == null) return null;
        return new ConversationResponse(
                conversation.getId(),
                UserTeaserResponse.from(conversation.getParticipant1(), mediaUrls),
                UserTeaserResponse.from(conversation.getParticipant2(), mediaUrls),
                MessageTeaserResponse.from(conversation.getLastMessage()),
                conversation.getUpdatedAt(),
                ConversationBookingResponse.from(conversation.getBooking(), mediaUrls)
        );
    }
}
