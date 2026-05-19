package com.campushub.campusbackend.domain.image.service;

import com.campushub.campusbackend.domain.image.model.Image;

/**
 * 图片存储服务接口，抽象物理存储细节。
 */
public interface ImageStorageService {

    String store(String fileName, String mimeType, byte[] content);

    void delete(Image image);
}

