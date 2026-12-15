package com.project.backend.Comment;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;


@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CommentResponse {

    private UUID id;
    private String content;

    private UUID userId;

    private String username;


    private UUID repositoryId;

    private LocalDateTime createdAt;
}

