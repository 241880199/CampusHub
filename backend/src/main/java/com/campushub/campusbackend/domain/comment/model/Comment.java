package com.campushub.campusbackend.domain.comment.model;

import com.campushub.campusbackend.domain.comment.enums.CommentStatus;
import com.campushub.campusbackend.domain.comment.enums.CommentTargetType;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 评论领域实体。
 */
public class Comment {
    private Long commentId;
    private CommentTargetType targetType;
    private Long targetId;
    private Long authorId;
    private Long parentCommentId;
    private String text;
    private Long likeCount;
    private CommentStatus status;
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;

    public Comment() {
        this.likeCount = 0L;
        this.status = CommentStatus.ACTIVE;
        this.createdDate = LocalDateTime.now();
        this.updatedDate = LocalDateTime.now();
    }

    public static Comment create(CommentTargetType targetType, Long targetId, Long authorId, Long parentCommentId, String text) {
        Comment comment = new Comment();
        comment.setTargetType(targetType);
        comment.setTargetId(targetId);
        comment.setAuthorId(authorId);
        comment.setParentCommentId(parentCommentId);
        comment.setText(text);
        return comment;
    }

    public void like() {
        this.likeCount = (likeCount == null ? 0L : likeCount) + 1;
        touchUpdatedDate();
    }

    public void markDeleted() {
        this.status = CommentStatus.DELETED;
        touchUpdatedDate();
    }

    public Long getCommentId() {
        return commentId;
    }

    public void setCommentId(Long commentId) {
        this.commentId = commentId;
    }

    public CommentTargetType getTargetType() {
        return targetType;
    }

    public void setTargetType(CommentTargetType targetType) {
        this.targetType = Objects.requireNonNull(targetType, "targetType cannot be null");
    }

    public Long getTargetId() {
        return targetId;
    }

    public void setTargetId(Long targetId) {
        this.targetId = Objects.requireNonNull(targetId, "targetId cannot be null");
    }

    public Long getAuthorId() {
        return authorId;
    }

    public void setAuthorId(Long authorId) {
        this.authorId = Objects.requireNonNull(authorId, "authorId cannot be null");
    }

    public Long getParentCommentId() {
        return parentCommentId;
    }

    public void setParentCommentId(Long parentCommentId) {
        this.parentCommentId = parentCommentId;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = requireNonBlank(text, "text");
    }

    public Long getLikeCount() {
        return likeCount;
    }

    public void setLikeCount(Long likeCount) {
        this.likeCount = likeCount == null ? 0L : likeCount;
    }

    public CommentStatus getStatus() {
        return status;
    }

    public void setStatus(CommentStatus status) {
        this.status = status == null ? CommentStatus.ACTIVE : status;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate == null ? LocalDateTime.now() : createdDate;
    }

    public LocalDateTime getUpdatedDate() {
        return updatedDate;
    }

    public void setUpdatedDate(LocalDateTime updatedDate) {
        this.updatedDate = updatedDate == null ? LocalDateTime.now() : updatedDate;
    }

    private void touchUpdatedDate() {
        this.updatedDate = LocalDateTime.now();
    }

    private String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " cannot be blank");
        }
        return value;
    }
}

