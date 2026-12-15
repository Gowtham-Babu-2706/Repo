package com.project.backend.Likes;

import com.project.backend.Repo.Repo;
import com.project.backend.Repo.RepoRepository;
import com.project.backend.User.User;
import com.project.backend.User.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class LikeService {
    private final LikeRepository likeRepository;
    private final UserRepository userRepository;
    private final RepoRepository repoRepository;

    public LikeService(LikeRepository likeRepository, UserRepository userRepository, RepoRepository repoRepository) {
        this.likeRepository = likeRepository;
        this.userRepository = userRepository;
        this.repoRepository = repoRepository;
    }

    public Long likesCount(UUID id) {
        return likeRepository.countByRepoId(id);
    }

    @Transactional
    public LikeEntity addLikes(UUID id, Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new RuntimeException("Authentication required");
        }
        String name = authentication.getName();
        User user = userRepository.findByUsername(name)
                .orElseThrow(() -> new RuntimeException("User Not Found"));
        Repo repo = repoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Repository Not Found"));

        return likeRepository.findByUserAndRepo(user, repo)
                .orElseGet(() -> {
                    LikeEntity like = new LikeEntity();
                    like.setUser(user);
                    like.setRepo(repo);
                    return likeRepository.save(like);
                });
    }

    @Transactional
    public void deleteLike(UUID id, Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new RuntimeException("Authentication required");
        }
        String name = authentication.getName();
        User user = userRepository.findByUsername(name)
                .orElseThrow(() -> new RuntimeException("User Not Found"));
        Repo repo = repoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Repository Not Found"));
        likeRepository.deleteByUserAndRepo(user, repo);
    }

    public boolean isLikedByUser(UUID id, Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            return false;
        }
        String name = authentication.getName();
        User user = userRepository.findByUsername(name).orElse(null);
        if (user == null) {
            return false;
        }
        Repo repo = repoRepository.findById(id).orElse(null);
        if (repo == null) {
            return false;
        }
        return likeRepository.existsByUserAndRepo(user, repo);
    }

    public LikeStatusResponse getRepoLikeStatus(UUID id, Authentication authentication) {
        Long count = likesCount(id);
        boolean liked = isLikedByUser(id, authentication);
        return new LikeStatusResponse(count, liked);
    }

    public List<Repo> getAllUserLikedRepo(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new RuntimeException("Authentication required");
        }
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User Not Found Exception"));
        List<LikeEntity> likeEntityList = likeRepository.findAllByUser(user);
        return likeEntityList.stream().map(LikeEntity::getRepo).toList();
    }
}
