package com.tnt.skipper.feature.messaging;

import com.fasterxml.jackson.databind.JsonNode;
import com.tnt.skipper.security.model.AuthUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;

@Controller
public class MessageController {

    private final MessagingFacade messagingFacade;

    /**
     * Constructor
     *
     * @param messagingFacade MessagingFacade
     */
    @Autowired
    public MessageController(MessagingFacade messagingFacade) {
        this.messagingFacade = messagingFacade;
    }

    @MessageMapping("/chat/{conversationId}")
    @SendTo("/topic/conversations/{conversationId}/messages")
    public MessageDto sendMessage(@DestinationVariable Long conversationId, JsonNode message, SimpMessageHeaderAccessor headerAccessor) {
        String messageStr = message.get("content").asText();
        if (!StringUtils.hasText(messageStr)) {
            return null;
        }

        UsernamePasswordAuthenticationToken authenticationToken = (UsernamePasswordAuthenticationToken) headerAccessor.getHeader("simpUser");
        AuthUser authUser = (AuthUser) authenticationToken.getPrincipal();
        MessageDto newMessage = messagingFacade.saveMessage(authUser.getId(), conversationId, messageStr);
        newMessage.setUuid(message.get("uuid").asText());
        return newMessage;
    }
}