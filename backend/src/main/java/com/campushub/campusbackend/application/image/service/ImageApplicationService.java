package com.campushub.campusbackend.application.image.service;

import com.campushub.campusbackend.application.image.dto.request.UploadImageRequest;
import com.campushub.campusbackend.application.image.dto.response.ImageItemResponse;

/**
 * 图片应用服务接口。
 */
public interface ImageApplicationService {

    ImageItemResponse upload(UploadImageRequest request, Long currentUserId);

    ImageItemResponse getById(Long imageId, Long currentUserId);

    void delete(Long imageId, Long currentUserId);
}

