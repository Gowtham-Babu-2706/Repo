package com.project.backend.Chat;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * ChatMessageRepository — Spring Data JPA repository for community chat messages.
 */
@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessageEntity, UUID> {

    /** Returns last 100 messages ordered oldest → newest for display. */
    List<ChatMessageEntity> findTop100ByOrderByCreatedAtAsc();
}
