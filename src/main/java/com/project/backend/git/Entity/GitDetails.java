package com.project.backend.git.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "git_details")
@AllArgsConstructor
@NoArgsConstructor
@Getter@Setter
public class GitDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(name = "full_name")
    private String fullName;

    @Column(columnDefinition = "TEXT")
    private String description;

    private Long stars;

    private Long forks;

    private Double watchers;

    private String language;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "open_issues")
    private Long openIssues;

    private String license;

    @Column(columnDefinition = "TEXT")
    private String topics;

    @Column(name = "size_kb")
    private Double sizeKb;

    @Column(name = "is_fork")
    private Boolean isFork;

    private Boolean archived;

    private String homepage;

    private String domain;

    @Column(name = "has_wiki")
    private Boolean hasWiki;

    @Column(name = "has_pages")
    private Boolean hasPages;

    @Column(name = "has_projects")
    private Boolean hasProjects;

    @Column(name = "pushed_at")
    private LocalDateTime pushedAt;

    @Column(name = "default_branch")
    private String defaultBranch;

    @Column(name = "owner_login")
    private String ownerLogin;

    @Column(name = "owner_type")
    private String ownerType;

    private Double rank;

    @Column(columnDefinition = "TEXT")
    private String item;


}