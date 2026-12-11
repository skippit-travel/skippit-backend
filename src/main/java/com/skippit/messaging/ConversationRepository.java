package com.skippit.messaging;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ConversationRepository extends JpaRepository<Conversation, Long>, JpaSpecificationExecutor<Conversation> {
    Page<Conversation> findAllByParticipant1Id(Long participant1, Pageable pageable);
    Page<Conversation> findAllByParticipant2Id(Long participant2, Pageable pageable);
    Page<Conversation> findAllByParticipant1IdOrParticipant2Id(Long participant1, Long participant2, Pageable pageable);

    @Query("SELECT c FROM Conversation c WHERE c.id = :id AND (c.participant1.id = :participant1 OR c.participant2.id = :participant2)")
    Optional<Conversation> getConversationByIdForUser(Long id, Long participant1, Long participant2);

    @Modifying
    @Query(
        "UPDATE Conversation c " +
        "SET c.lastMessage = (" +
            "SELECT m FROM Message m " +
            "WHERE m.conversation = c " +
            "AND m.id != :messageId " +
            "ORDER BY m.insertedAt DESC, m.id DESC " +
            "LIMIT 1" +
        ") " +
        "WHERE c.lastMessage.id = :messageId"
    )
    void replaceLastMessage(Long messageId);

    @Query(
        "SELECT COUNT(c) FROM Conversation c JOIN c.lastMessage m " +
        "WHERE (c.participant1.id = :userId OR c.participant2.id = :userId) " +
        "AND m.sender.id != :userId " +
        "AND m.status != com.skippit.messaging.MessageStatus.READ"
    )
    long countUnread(Long userId);
}
