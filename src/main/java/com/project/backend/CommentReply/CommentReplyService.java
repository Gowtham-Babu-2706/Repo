package com.project.backend.CommentReply;

import com.project.backend.Comment.CommentEntity;
import com.project.backend.Comment.CommentRepository;
import com.project.backend.User.User;
import com.project.backend.User.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class CommentReplyService {
    private final CommentReplyRepository commentReplyRepository;
    private final UserRepository userRepository;
    private final CommentRepository commentRepository;

    public CommentReplyService(CommentReplyRepository commentReplyRepository, UserRepository userRepository, CommentRepository commentRepository) {
        this.commentReplyRepository = commentReplyRepository;
        this.userRepository = userRepository;
        this.commentRepository = commentRepository;
    }

    public List<CommentReplyResponse> getAllTheComment(UUID id) {
        List<CommentReplyEntity> commentReplyEntityList = commentReplyRepository.findAllByCommentIdOrderByCreatedAtAsc(id);
        return commentReplyEntityList.stream()
                .map(reply -> CommentReplyResponse.builder()
                        .id(reply.getId())
                        .content(reply.getContent())
                        .commentId(reply.getComment().getId())
                        .userId(reply.getUser().getId())
                        .username(reply.getUser().getUsername())
                        .createdAt(reply.getCreatedAt())
                        .build()
                ).toList();
    }

    public CommentReplyResponse postCommentReply(CommentReplyRequest value, UUID id, Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found: " + authentication.getName()));
        CommentEntity comment = commentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Comment not found: " + id));

        CommentReplyEntity commentReplyEntity = CommentReplyEntity.builder()
                .content(value.getContent())
                .user(user)
                .comment(comment)
                .build();

        CommentReplyEntity saved = commentReplyRepository.save(commentReplyEntity);

        return CommentReplyResponse.builder()
                .id(saved.getId())
                .content(saved.getContent())
                .commentId(saved.getComment().getId())
                .userId(saved.getUser().getId())
                .username(saved.getUser().getUsername())
                .createdAt(saved.getCreatedAt())
                .build();
    }

    public void deleteByID(UUID commentReplyId) {
        commentReplyRepository.deleteById(commentReplyId);
    }
}
