package com.project.backend.Likes;

import com.project.backend.Repo.Repo;
import com.project.backend.User.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LikeRepository extends JpaRepository<LikeEntity, UUID> {
    Long countByRepoId(UUID repoId);
    void deleteByUserAndRepo(User user, Repo repo);
    boolean existsByUserAndRepo(User user, Repo repo);
    Optional<LikeEntity> findByUserAndRepo(User user, Repo repo);
    List<LikeEntity> findAllByUser(User user);
}
