package com.project.backend.CommentReply;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v3/comment/{id}/reply")
public class CommentReplyController {

    private final CommentReplyService commentReplyService;

    public CommentReplyController(CommentReplyService commentReplyService) {
        this.commentReplyService = commentReplyService;
    }

    @GetMapping("")
    public ResponseEntity<List<CommentReplyResponse>> getAllTheComment(@PathVariable UUID id) {
        return ResponseEntity.ok(commentReplyService.getAllTheComment(id));
    }

    @PostMapping
    public ResponseEntity<CommentReplyResponse> postCommentReply(@RequestBody  CommentReplyRequest value, @PathVariable UUID id, Authentication authentication) {
        return ResponseEntity.ok(commentReplyService.postCommentReply(value,id,authentication));
    }

    @DeleteMapping("/{commentReplyId}")
    public ResponseEntity<Void> deleteByID(@PathVariable UUID commentReplyId) {
        commentReplyService.deleteByID(commentReplyId);
        return ResponseEntity.noContent().build();
    }
}
