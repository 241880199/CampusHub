package com.campushub.campusbackend.domain.image.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 图片领域实体。
 */
public class Image {
    private Long imageId;
    private Long uploaderId;
    private String url;
    private String name;
    private Long size;
    private String mimeType;
    private String description;
    private LocalDateTime uploadedDate;

    public Image() {
        this.uploadedDate = LocalDateTime.now();
    }

    public static Image uploadImage(Long uploaderId, String url, String name, Long size, String mimeType, String description) {
        Image image = new Image();
        image.setUploaderId(uploaderId);
        image.setUrl(url);
        image.setName(name);
        image.setSize(size);
        image.setMimeType(mimeType);
        image.setDescription(description);
        return image;
    }

    public boolean isValidImageType() {
        return mimeType != null && mimeType.toLowerCase().startsWith("image/");
    }

    public Double getFileSizeInMB() {
        if (size == null) {
            return null;
        }
        return size / 1024.0 / 1024.0;
    }

    public Long getImageId() {
        return imageId;
    }

    public void setImageId(Long imageId) {
        this.imageId = imageId;
    }

    public Long getUploaderId() {
        return uploaderId;
    }

    public void setUploaderId(Long uploaderId) {
        this.uploaderId = Objects.requireNonNull(uploaderId, "uploaderId cannot be null");
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = requireNonBlank(url, "url");
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = requireNonBlank(name, "name");
    }

    public Long getSize() {
        return size;
    }

    public void setSize(Long size) {
        this.size = Objects.requireNonNull(size, "size cannot be null");
    }

    public String getMimeType() {
        return mimeType;
    }

    public void setMimeType(String mimeType) {
        this.mimeType = requireNonBlank(mimeType, "mimeType");
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getUploadedDate() {
        return uploadedDate;
    }

    public void setUploadedDate(LocalDateTime uploadedDate) {
        this.uploadedDate = uploadedDate == null ? LocalDateTime.now() : uploadedDate;
    }

    private String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " cannot be blank");
        }
        return value;
    }
}

