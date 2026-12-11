package com.skippit.messaging;

import com.skippit.user.User;

public record UnreadMessageEmail(String recipient, String senderName, Long conversationId) {
    public static UnreadMessageEmail from(Message message) {
        User sender = message.getSender();
        Conversation conversation = message.getConversation();
        return new UnreadMessageEmail(
                conversation.otherParticipant(sender).getCredentials().findContactEmail().orElseThrow(),
                sender.getUserDetails() == null ? null : sender.getUserDetails().getFirstName(),
                conversation.getId()
        );
    }
}
