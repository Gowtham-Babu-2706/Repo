package com.project.backend.GitHub;

import lombok.*;

@Builder
@Setter
@Getter
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GitHubRepoDto {

    private Long githubId;
    private String repoName;
    private String fullName;
    private String description;
    private String language;
    private int stars;
    private int forks;
    private String htmlUrl;
    private String cloneUrl;
    private String owner;
    private boolean isPrivate;


}
