package com.skippit.messaging;

import com.skippit.push.PushNotifier;
import com.skippit.storage.MediaUrls;
import com.skippit.user.User;
import com.skippit.user.UserService;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@Service
public class MessagingFacade {
    private final MediaUrls mediaUrls;

    private final UserService userService;
    private final MessagingService messagingService;
    private final PushNotifier pushNotifier;

    public MessagingFacade(UserService userService, MessagingService messagingService, MediaUrls mediaUrls, PushNotifier pushNotifier) {
        this.mediaUrls = mediaUrls;
        this.userService = userService;
        this.messagingService = messagingService;
        this.pushNotifier = pushNotifier;
    }

    @Transactional
    public MessageResponse saveMessage(Long userId, Long conversationId, String content) {
        User user = userService.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Optional<Conversation> conversationOptional = messagingService.getConversation(conversationId, user.getId());
        if (conversationOptional.isEmpty()) {
            return null;
        }

        Conversation conversation = conversationOptional.get();
        Message message = Message.create(user, conversation, content);
        message = messagingService.save(message);

        conversation.setLastMessage(message);
        conversation = messagingService.save(conversation);
        message.setConversation(conversation);
        pushNotifier.messageSent(user, conversation, content);

        return MessageResponse.from(message, mediaUrls);
    }
}
