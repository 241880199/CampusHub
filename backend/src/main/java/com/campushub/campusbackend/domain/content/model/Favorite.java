package com.campushub.campusbackend.domain.content.model;

import com.campushub.campusbackend.domain.content.enums.ContentType;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 收藏领域实体。
 */
public class Favorite {
    private Long favoriteId;
    private Long userId;
    private Long contentId;
    private ContentType contentType;
    private LocalDateTime createdDate;

    public Favorite() {
        this.createdDate = LocalDateTime.now();
    }

    public static Favorite create(Long userId, Long contentId, ContentType contentType) {
        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setContentId(contentId);
        favorite.setContentType(contentType);
        return favorite;
    }

    public Long getFavoriteId() {
        return favoriteId;
    }

    public void setFavoriteId(Long favoriteId) {
        this.favoriteId = favoriteId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = Objects.requireNonNull(userId, "userId cannot be null");
    }

    public Long getContentId() {
        return contentId;
    }

    public void setContentId(Long contentId) {
        this.contentId = Objects.requireNonNull(contentId, "contentId cannot be null");
    }

    public ContentType getContentType() {
        return contentType;
    }

    public void setContentType(ContentType contentType) {
        this.contentType = Objects.requireNonNull(contentType, "contentType cannot be null");
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate == null ? LocalDateTime.now() : createdDate;
    }
}

