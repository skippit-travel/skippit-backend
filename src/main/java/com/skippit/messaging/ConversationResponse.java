package com.skippit.messaging;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.booking.ConversationBookingResponse;
import com.skippit.storage.MediaUrls;
import com.skippit.user.UserTeaserResponse;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ConversationResponse(
        @NotNull Long id,
        @NotNull UserTeaserResponse participant1,
        @NotNull UserTeaserResponse participant2,
        MessageTeaserResponse lastMessage,
        @NotNull LocalDateTime updatedAt,
        @NotNull ConversationBookingResponse booking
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
