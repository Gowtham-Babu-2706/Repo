package com.project.backend.Comment;

import com.project.backend.Repo.Repo;
import com.project.backend.Repo.RepoRepository;
import com.project.backend.User.User;
import com.project.backend.User.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

/**
 * CommentService — business logic for repository comments.
 *
 * Data flow:
 *   POST /api/v3/repos/{repoId}/comments  →  savePost()
 *   GET  /api/v3/repos/{repoId}/comments  →  getAllComments()
 *
 * Authentication note:
 *   The JWT subject is the user's **username** (set in JwtService#generateToken).
 *   Spring Security stores that subject as Authentication#getName(), so we look
 *   up the user by username — NOT by email.
 */
@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final UserRepository userRepository;
    private final RepoRepository repoRepository;

    public CommentService(CommentRepository commentRepository,
                          UserRepository userRepository,
                          RepoRepository repoRepository) {
        this.commentRepository = commentRepository;
        this.userRepository = userRepository;
        this.repoRepository = repoRepository;
    }

    /**
     * Persists a new comment on a repository.
     *
     * @param repoId         UUID of the target repository (from URL path).
     * @param body           Request body containing the comment content.
     * @param authentication Spring Security principal — getName() returns the JWT subject (username).
     * @return A {@link CommentResponse} DTO with the saved comment data.
     * @throws RuntimeException if the user or repository is not found.
     */
    public CommentResponse savePost(UUID repoId, CreateCommentRequest body, Authentication authentication) {
        // JWT subject is the username — look up by username, not email
        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));

        Repo repo = repoRepository.findById(repoId)
                .orElseThrow(() -> new RuntimeException("Repository not found: " + repoId));

        // Build and persist the comment entity
        CommentEntity comment = CommentEntity.builder()
                .content(body.getContent())
                .repo(repo)
                .user(user)
                .build();
        commentRepository.save(comment);

        // Map to response DTO — @PrePersist on CommentEntity sets createdAt before save
        return CommentResponse.builder()
                .id(comment.getId())
                .userId(user.getId())
                .content(body.getContent())
                .repositoryId(repo.getId())
                .username(user.getUsername())
                .createdAt(comment.getCreatedAt())
                .build();
    }

    /**
     * Retrieves all comments for a repository, newest first.
     *
     * @param repoId UUID of the repository whose comments are requested.
     * @return List of {@link CommentResponse} DTOs ordered by createdAt DESC.
     * @throws RuntimeException if the repository is not found.
     */

    public List<CommentResponse> getAllComments(UUID repoId) {
        // Verify repo exists before querying comments
        repoRepository.findById(repoId)
                .orElseThrow(() -> new RuntimeException("Repository not found: " + repoId));

        List<CommentEntity> commentEntityList =
                commentRepository.findByRepoIdOrderByCreatedAtDesc(repoId);

        // Map each entity to a DTO (strips internal JPA relations)
        return commentEntityList.stream()
                .map(DtoMapper::toDto)
                .toList();
    }

    public CommentResponse updateCommentById(UUID id,String content) {
        CommentEntity comment = commentRepository.getReferenceById(id);
        comment.setContent(content);
        CommentEntity newComment = commentRepository.save(comment);
        return CommentResponse.builder()
                .id(newComment.getId())
                .userId(newComment.getUser().getId())
                .content(newComment.getContent())
                .repositoryId(newComment.getRepo().getId())
                .username(newComment.getUser().getUsername())
                .createdAt(comment.getCreatedAt())
                .build();
    }

    public String deleteCommentById(UUID id)
    {
        commentRepository.deleteById(id);
        return "Deleted Succesfully";
    }
}

