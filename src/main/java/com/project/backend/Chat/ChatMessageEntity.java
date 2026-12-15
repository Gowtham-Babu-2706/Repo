package com.project.backend.Chat;

import com.project.backend.User.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * ChatMessageEntity — JPA entity for global community chat messages.
 *
 * Global chat room: NOT tied to any repository. Any authenticated user can post.
 */
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
public class ChatMessageEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /** The text content of the message. Max 1000 characters, cannot be null. */
    @Column(nullable = false, length = 1000)
    private String content;

    /** Author of the message (lazy-loaded to avoid N+1). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    /** Timestamp set automatically on first persist. */
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }
}
