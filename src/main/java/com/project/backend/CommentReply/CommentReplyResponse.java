package com.project.backend.CommentReply;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CommentReplyResponse {

    private UUID id;

    private String content;

    private UUID commentId;

    private UUID userId;

    private String username;

    private LocalDateTime createdAt;
}
