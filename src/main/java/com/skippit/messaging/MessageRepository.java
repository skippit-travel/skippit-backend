package com.skippit.messaging;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long>, JpaSpecificationExecutor<Message> {
    Page<Message> findByConversationId(Long conversationId, Pageable pageable);
    Optional<Message> findByIdAndConversationId(Long id, Long conversationId);
    boolean existsByIdAndConversationIdAndSenderId(Long id, Long conversationId, Long senderId);

    @Query(value = "SELECT m FROM Message m WHERE m.conversation.id = :conversationId AND m.insertedAt < :cursor ORDER BY m.insertedAt DESC")
    Slice<Message> findAllByConversationIdWithCursor(@Param("conversationId") Long conversationId, @Param("cursor") ZonedDateTime cursor, Pageable pageable);

    @Modifying
    @Query(
        "UPDATE #{#entityName} " +
        "SET status = com.skippit.messaging.MessageStatus.READ " +
        "WHERE id IN (" +
            "SELECT m.id FROM #{#entityName} m " +
            "JOIN m.conversation c " +
            "WHERE c.id = :conversationId " +
            "AND m.sender.id != :senderId " +
            "AND (c.participant1.id = :senderId OR c.participant2.id = :senderId)" +
            "AND (m.status = com.skippit.messaging.MessageStatus.SENT OR m.status = com.skippit.messaging.MessageStatus.DELIVERED)" +
        ")"
    )
    int markConversationMessagesRead(@Param("senderId") Long senderId, @Param("conversationId") Long conversationId);

    @Query(
        "SELECT m FROM Message m JOIN FETCH m.sender JOIN FETCH m.conversation " +
        "WHERE m.status != com.skippit.messaging.MessageStatus.READ " +
        "AND m.insertedAt BETWEEN :after AND :before " +
        "AND NOT EXISTS (" +
            "SELECT other.id FROM Message other " +
            "WHERE other.conversation = m.conversation " +
            "AND other.sender = m.sender " +
            "AND other.status != com.skippit.messaging.MessageStatus.READ " +
            "AND (other.emailedAt IS NOT NULL OR (other.id < m.id AND other.insertedAt >= :after))" +
        ")"
    )
    List<Message> findFirstUnreadNotEmailed(@Param("after") ZonedDateTime after, @Param("before") ZonedDateTime before);

    @Modifying
    @Query("UPDATE Message m SET m.emailedAt = :now WHERE m.id = :id AND m.status != com.skippit.messaging.MessageStatus.READ")
    int markEmailedIfUnread(@Param("id") Long id, @Param("now") ZonedDateTime now);
}
