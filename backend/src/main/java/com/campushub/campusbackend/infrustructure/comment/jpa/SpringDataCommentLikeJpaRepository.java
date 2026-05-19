package com.campushub.campusbackend.infrustructure.comment.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data JPA 评论点赞仓储。
 */
public interface SpringDataCommentLikeJpaRepository extends JpaRepository<CommentLikeJpaEntity, Long> {

    boolean existsByCommentIdAndUserId(Long commentId, Long userId);

    void deleteByCommentIdAndUserId(Long commentId, Long userId);

    long countByCommentId(Long commentId);
}

