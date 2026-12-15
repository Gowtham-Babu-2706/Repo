package com.project.backend.CommentReply;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CommentReplyRepository extends JpaRepository<CommentReplyEntity, UUID> {
    List<CommentReplyEntity> findAllByCommentId(UUID id);
    List<CommentReplyEntity> findAllByCommentIdOrderByCreatedAtAsc(UUID id);
}
