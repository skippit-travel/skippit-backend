package com.skippit.feature.messaging;

import com.skippit.service.file.storage.MediaUrls;

import com.skippit.model.user.User;
import com.skippit.service.user.UserService;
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

    public MessagingFacade(UserService userService, MessagingService messagingService, MediaUrls mediaUrls) {
        this.mediaUrls = mediaUrls;
        this.userService = userService;
        this.messagingService = messagingService;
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

        return MessageResponse.from(message, mediaUrls);
    }
}
