package com.project.backend.Likes;

import com.project.backend.Repo.Repo;
import com.project.backend.User.User;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class LikeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name="user_like_id")
    private User user;

    @ManyToOne
    @JoinColumn(name = "user_liked_repo_id")
    private Repo repo;
}
