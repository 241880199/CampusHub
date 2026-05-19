package com.campushub.campusbackend.domain.comment.repository;

/**
 * 评论点赞仓储接口。
 */
public interface CommentLikeRepository {

    boolean existsByCommentIdAndUserId(Long commentId, Long userId);

    void save(Long commentId, Long userId);

    void deleteByCommentIdAndUserId(Long commentId, Long userId);

    long countByCommentId(Long commentId);
}

