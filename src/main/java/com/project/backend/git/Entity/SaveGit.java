package com.project.backend.git.Entity;

import com.project.backend.user.entity.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_git")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SaveGit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Repository Name
    @Column(nullable = false)
    private String name;

    // username/repo-name
    @Column(name = "full_name", nullable = false)
    private String fullName;

    // Short Description
    @Column(columnDefinition = "TEXT")
    private String description;

    // Main Language
    private String language;

    @Column(columnDefinition = "TEXT")
    private String topics;

    // Optional Link
    private String homepage;

    // Auto insert before save
    @PrePersist
    public void prePersist() {
        // Auto Time
        LocalDateTime createdAt = LocalDateTime.now();
    }

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
}