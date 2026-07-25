package com.project.backend.Comment;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * CommentResponse — DTO returned to the frontend for every comment operation.
 *
 * This is the public API contract; never expose the raw {@link CommentEntity}
 * (which contains JPA-managed relations that cause serialization issues).
 *
 * Populated by {@link DtoMapper#toDto(CommentEntity)}.
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CommentResponse {

    /** The internal UUID of this comment (useful for delete/edit in future). */
    private UUID id;

    /** The text body of the comment. */
    private String content;

    /** UUID of the user who authored this comment. */
    private UUID userId;

    /** Human-readable username of the author (avoids extra API calls on the frontend). */
    private String username;

    /** UUID of the repository this comment belongs to. */
    private UUID repositoryId;

    /** When this comment was first persisted (set by @PrePersist). */
    private LocalDateTime createdAt;
}

