package com.project.backend.Repo;

import com.project.backend.Comment.CommentEntity;
import com.project.backend.User.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Repo — JPA entity representing a GitHub repository saved to our database.
 *
 * Data sources:
 *   - Created manually by the user via POST /api/v3/repo
 *   - Synced from GitHub via POST /api/v3/github/sync (OAuthSuccessHandler / GitHub API)
 *
 * Key fields:
 *   githubId       — the numeric ID from GitHub's API (used to detect duplicates on sync)
 *   repoName       — short name as it appears in the UI (e.g. "my-project")
 *   name           — full name including owner (e.g. "alice/my-project")
 *   fullLink       — browser URL to the GitHub repo (https://github.com/alice/my-project)
 *   repositoryUrl  — Git clone URL (may be SSH or HTTPS)
 *   techStack      — freeform label or primary language set during manual creation
 *   readMe         — TEXT column storing raw README content (can be large)
 *
 * Relationships:
 *   ManyToOne → {@link User}           (user_id FK) — the owner
 *   OneToMany → {@link CommentEntity}  (repo_id FK) — comments on this repo
 */
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
public class Repo {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private Long githubId;

    private String repoName; // local name or standard name

    private String name; // full name (e.g. owner/repo)

    private String fullLink; // URL to GitHub repo

    private String techStack; // primary language or custom techstack details

    @Column(columnDefinition = "TEXT")
    private String readMe;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String language;

    private Integer stars;

    private Integer forksCount;

    private String visibility; // e.g. public or private

    private String defaultBranch;

    private String repositoryUrl;

    private String owner;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private LocalDateTime lastPushDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @OneToMany(mappedBy = "repo", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CommentEntity> commentEntityList;

}
