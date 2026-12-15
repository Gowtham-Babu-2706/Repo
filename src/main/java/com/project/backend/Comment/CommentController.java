package com.project.backend.Comment;

import org.springframework.security.core.Authentication;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * CommentController — REST endpoints for per-repository comments.
 *
 * Base URL: /api/v3/repos/{repoId}/comments
 *
 * All endpoints require a valid JWT (enforced by JwtAuthenticationFilter).
 * The {repoId} path variable is the UUID of the repository stored in our DB.
 */
@RestController
@RequestMapping("/api/v3/repos/{repoId}/comments")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }


    @PostMapping
    public ResponseEntity<CommentResponse> savePost(
            @PathVariable UUID repoId,
            @RequestBody CreateCommentRequest body,
            Authentication authentication) {
        return ResponseEntity.ok(commentService.savePost(repoId, body, authentication));
    }

    @GetMapping
    public ResponseEntity<List<CommentResponse>> getAllComments(@PathVariable UUID repoId) {
        return ResponseEntity.ok(commentService.getAllComments(repoId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CommentResponse> updateCommentById(@PathVariable UUID id,@RequestBody String content)
    {
        return ResponseEntity.ok(commentService.updateCommentById(id,content));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCommentById(@PathVariable UUID id)
    {
        return ResponseEntity.ok(commentService.deleteCommentById(id));
    }
}

