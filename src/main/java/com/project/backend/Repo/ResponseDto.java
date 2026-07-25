package com.project.backend.Repo;

import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class ResponseDto {
    private UUID id;
    private Long githubId;
    private String repoName;
    private String name;
    private String fullLink;
    private String techStack;
    private String readMe;
    private String description;
    private String language;
    private Integer stars;
    private Integer forksCount;
    private String visibility;
    private String defaultBranch;
    private String repositoryUrl;
    private String owner;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime lastPushDate;
}
