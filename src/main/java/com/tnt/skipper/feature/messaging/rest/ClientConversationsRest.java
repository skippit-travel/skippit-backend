package com.tnt.skipper.feature.messaging.rest;

import com.tnt.skipper.feature.messaging.ConversationDto;
import com.tnt.skipper.feature.messaging.MessagingService;
import com.tnt.skipper.feature.messaging.TransformConversation;
import com.tnt.skipper.security.model.AuthUser;
import com.tnt.skipper.security.utils.CurrentUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "${skippit.rest.api-url}/client/conversations")
public class ClientConversationsRest {

    private final MessagingService messagingService;

    /**
     * Constructor
     *
     * @param messagingService MessagingService
     */
    @Autowired
    public ClientConversationsRest(MessagingService messagingService) {
        this.messagingService = messagingService;
    }

    @GetMapping
    public ResponseEntity<Page<ConversationDto>> getClientConversations(@CurrentUser AuthUser user) {
        return ResponseEntity.ok(
            messagingService.getClientConversations(user.getId())
                .map(TransformConversation::toDto)
        );
    }
}
