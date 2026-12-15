package com.project.backend.User;

import com.project.backend.Comment.CommentEntity;
import com.project.backend.Likes.LikeEntity;
import com.project.backend.Repo.Repo;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Entity
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String username;

    private String password;


    private String githubUsername;

    private String githubToken;

    @OneToMany(mappedBy = "user",cascade = CascadeType.ALL,orphanRemoval = true)
    private List<Repo> repoList;

    @OneToMany(mappedBy = "user")
    private List<LikeEntity> likeEntityList;
}
