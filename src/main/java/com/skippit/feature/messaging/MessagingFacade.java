package com.skippit.feature.messaging;

import com.skippit.service.file.storage.MediaUrls;

import com.skippit.model.user.User;
import com.skippit.service.user.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service(MessagingFacade.SPRING_KEY)
public class MessagingFacade {
    private final MediaUrls mediaUrls;

    public static final String SPRING_KEY = "com.skippit.feature.messaging.MessagingFacade";

    private final UserService userService;
    private final MessagingService messagingService;

    /**
     * Constructor
     *
     * @param userService UserServices
     * @param messagingService MessagingService
     */
    @Autowired
    public MessagingFacade(UserService userService, MessagingService messagingService, MediaUrls mediaUrls) {
        this.mediaUrls = mediaUrls;
        this.userService = userService;
        this.messagingService = messagingService;
    }

    @Transactional
    public MessageDto saveMessage(Long userId, Long conversationId, String content) {
        User user = userService.findOne(userId);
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

        return TransformMessage.toDto(message, mediaUrls);
    }
}
