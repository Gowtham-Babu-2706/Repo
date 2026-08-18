package com.project.backend.Repo;

import com.project.backend.Comment.CommentEntity;
import com.project.backend.Likes.LikeEntity;
import com.project.backend.User.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;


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

    @OneToMany(mappedBy = "repo")
    private List<LikeEntity> likeEntityList;
}
