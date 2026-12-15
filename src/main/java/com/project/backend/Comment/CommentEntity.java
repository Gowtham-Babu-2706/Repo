package com.project.backend.Comment;

import com.project.backend.CommentReply.CommentReplyEntity;
import com.project.backend.Repo.Repo;
import com.project.backend.User.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * CommentEntity — JPA entity representing a user comment on a repository.
 *
 * Table: comment_entity (default, lowercase class name)
 *
 * Relationships:
 *   - Many comments → One {@link User}  (user_id FK)
 *   - Many comments → One {@link Repo}  (repo_id FK)
 *
 * Lifecycle:
 *   createdAt is set automatically via {@link #prePersist()} before the entity
 *   is first written to the database.
 */
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
public class CommentEntity {

    /** Auto-generated UUID primary key. */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /** The text content of the comment. Max 1000 characters, cannot be null. */
    @Column(nullable = false, length = 1000)
    private String content;

    /**
     * The user who authored the comment.
     * Loaded lazily to avoid N+1 queries when fetching lists of comments.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    /**
     * The repository this comment belongs to.
     * Uses default EAGER loading (no fetch type specified).
     */
    @ManyToOne
    @JoinColumn(name = "repo_id")
    private Repo repo;

    @OneToMany(mappedBy = "comment",cascade = CascadeType.ALL)
    private List<CommentReplyEntity> commentReplyEntityList;

    /** Timestamp set automatically on first persist — never updated after that. */
    private LocalDateTime createdAt;

    /**
     * JPA lifecycle callback: sets {@code createdAt} to now() before first INSERT.
     * This runs inside the same transaction as the save.
     */
    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }
}


