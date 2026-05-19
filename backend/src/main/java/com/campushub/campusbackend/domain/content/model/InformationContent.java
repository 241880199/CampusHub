package com.campushub.campusbackend.domain.content.model;

import com.campushub.campusbackend.domain.content.enums.ContentType;

/**
 * 资讯内容领域实体。
 */
public class InformationContent extends Content {
    private Long likeCount;
    private Long commentCount;

    public InformationContent() {
        super(ContentType.INFORMATION);
        this.likeCount = 0L;
        this.commentCount = 0L;
    }

    public Long getLikeCount() {
        return likeCount;
    }

    public void setLikeCount(Long likeCount) {
        this.likeCount = likeCount == null ? 0L : likeCount;
    }

    public Long getCommentCount() {
        return commentCount;
    }

    public void setCommentCount(Long commentCount) {
        this.commentCount = commentCount == null ? 0L : commentCount;
    }
}

