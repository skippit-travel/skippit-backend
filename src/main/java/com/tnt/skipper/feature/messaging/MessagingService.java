package com.tnt.skipper.feature.messaging;

import com.tnt.skipper.dto.filters.CursorPageable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZonedDateTime;
import java.util.Optional;

@Service(MessagingService.SPRING_KEY)
@Transactional(propagation=Propagation.REQUIRED)
public class MessagingService {
    public static final String SPRING_KEY = "com.tnt.skipper.feature.messaging.MessagingService";

    private final MessageRepository messageRepository;
    private final ConversationRepository conversationRepository;

    /**
     * Constructor
     *
     * @param messageRepository MessageRepository
     * @param conversationRepository ConversationRepository
     */
    @Autowired
    public MessagingService(MessageRepository messageRepository, ConversationRepository conversationRepository) {
        this.messageRepository = messageRepository;
        this.conversationRepository = conversationRepository;
    }

    public Page<Message> getMessagesForConversation(Long conversationId, Pageable pageable) {
        return messageRepository.findByConversationId(conversationId, pageable);
    }

    public Slice<Message> getMessagesForConversation(Long conversationId, CursorPageable pageable) {
        ZonedDateTime cursor = pageable.getCursor() != null ? pageable.getCursor() : ZonedDateTime.now();
        Pageable pageRequest = PageRequest.of(0, pageable.getSize(), Sort.by(Sort.Direction.DESC, "insertedAt"));
        return messageRepository.findAllByConversationIdWithCursor(conversationId, cursor, pageRequest);
    }

    public Optional<Conversation> getConversation(Long conversationId, Long userId) {
        return conversationRepository.getConversationByIdForUser(conversationId, userId, userId);
    }

    public Page<Conversation> getConversations(Long userId, Pageable pageable) {
        return conversationRepository.findAllByParticipant1IdOrParticipant2Id(userId, userId, pageable);
    }

    public Page<Conversation> getClientConversations(Long userId) {
        return conversationRepository.findAllByParticipant1Id(userId, Pageable.unpaged());
    }

    public Page<Conversation> getBusinessConversations(Long userId) {
        return conversationRepository.findAllByParticipant2Id(userId, Pageable.unpaged());
    }

    public Optional<Message> getMessage(Long conversationId, Long messageId, Long userId) {
        return messageRepository.findByIdAndConversationId(messageId, conversationId)
                .filter(message -> message.getConversation().isParticipant(userId));
    }

    public Conversation save(Conversation conversation) {
        return conversationRepository.save(conversation);
    }

    public Message save(Message message) {
        return messageRepository.save(message);
    }

    public int markConversationRead(Long senderId, Long conversationId) {
        return messageRepository.markConversationMessagesRead(senderId, conversationId);
    }

    public boolean deleteMessage(Long conversationId, Long messageId, Long userId) {
        Optional<Message> messageOptional = messageRepository.findByIdAndConversationId(messageId, conversationId)
                .filter(message -> message.getConversation().isParticipant(userId));
        if (messageOptional.isPresent()) {
            messageRepository.delete(messageOptional.get());
            return true;
        }
        return false;
    }
}
