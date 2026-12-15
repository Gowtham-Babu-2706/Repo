package com.project.backend.Comment;

import com.project.backend.Repo.Repo;
import com.project.backend.Repo.ResponseDto;
import com.project.backend.User.User;

/**
 * DtoMapper — converts {@link CommentEntity} JPA objects into {@link CommentResponse} DTOs.
 *
 * Exists purely as a static utility to keep mapping logic out of the service layer.
 * Note: unused imports (Repo, ResponseDto, User) are left here from scaffolding —
 * they can be removed in a cleanup pass.
 */
public class DtoMapper {

    /**
     * Maps a single {@link CommentEntity} to a {@link CommentResponse}.
     *
     * Accesses entity.getUser() and entity.getRepo() — these must NOT be
     * null (enforced by the @Column(nullable=false) / @ManyToOne constraints).
     *
     * @param comment the persisted comment entity (must not be null).
     * @return a populated {@link CommentResponse} ready for JSON serialization.
     */
    public static CommentResponse toDto(CommentEntity comment) {
        CommentResponse commentResponse = new CommentResponse();

        commentResponse.setId(comment.getId());
        commentResponse.setContent(comment.getContent());
        commentResponse.setUsername(comment.getUser().getUsername());  // lazy-load user
        commentResponse.setUserId(comment.getUser().getId());
        commentResponse.setRepositoryId(comment.getRepo().getId());
        commentResponse.setCreatedAt(comment.getCreatedAt());

        return commentResponse;
    }
}

