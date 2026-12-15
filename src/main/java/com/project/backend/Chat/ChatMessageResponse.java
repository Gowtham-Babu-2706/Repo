package com.project.backend.Chat;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * ChatMessageResponse — DTO returned to the frontend for every chat message operation.
 * Never expose the raw ChatMessageEntity (JPA-managed relations cause serialization issues).
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ChatMessageResponse {

    private UUID id;
    private String content;
    private UUID userId;
    private String username;
    private LocalDateTime createdAt;
}
