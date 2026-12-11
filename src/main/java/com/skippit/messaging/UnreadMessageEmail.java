package com.skippit.messaging;

import com.skippit.email.Recipient;
import com.skippit.user.User;

public record UnreadMessageEmail(Recipient recipient, String senderName, Long conversationId) {
    public static UnreadMessageEmail from(Message message) {
        User sender = message.getSender();
        Conversation conversation = message.getConversation();
        return new UnreadMessageEmail(
                conversation.otherParticipant(sender).findRecipient().orElseThrow(),
                sender.getUserDetails() == null ? null : sender.getUserDetails().getFirstName(),
                conversation.getId()
        );
    }
}
