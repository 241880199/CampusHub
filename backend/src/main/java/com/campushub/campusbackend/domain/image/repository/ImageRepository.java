package com.campushub.campusbackend.domain.image.repository;

import com.campushub.campusbackend.domain.image.model.Image;
import java.util.Optional;

/**
 * 图片仓储接口。
 */
public interface ImageRepository {

    Optional<Image> findById(Long imageId);

    void save(Image image);

    void deleteById(Long imageId);
}

