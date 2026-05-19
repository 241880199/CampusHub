package com.campushub.campusbackend.infrustructure.image.persistence;

import com.campushub.campusbackend.domain.image.model.Image;
import com.campushub.campusbackend.domain.image.repository.ImageRepository;
import com.campushub.campusbackend.infrustructure.image.jpa.ImageJpaEntity;
import com.campushub.campusbackend.infrustructure.image.jpa.SpringDataImageJpaRepository;
import java.util.Optional;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

/**
 * 基于 Spring Data JPA 的图片仓储实现。
 */
@Repository
@Primary
public class MysqlImageRepository implements ImageRepository {
    private final SpringDataImageJpaRepository jpaRepository;

    public MysqlImageRepository(SpringDataImageJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<Image> findById(Long imageId) {
        return jpaRepository.findById(imageId).map(this::toDomain);
    }

    @Override
    public void save(Image image) {
        ImageJpaEntity saved = jpaRepository.save(toEntity(image));
        image.setImageId(saved.getImageId());
    }

    @Override
    public void deleteById(Long imageId) {
        jpaRepository.deleteById(imageId);
    }

    private Image toDomain(ImageJpaEntity entity) {
        Image image = new Image();
        image.setImageId(entity.getImageId());
        image.setUploaderId(entity.getUploaderId());
        image.setUrl(entity.getUrl());
        image.setName(entity.getName());
        image.setSize(entity.getSize());
        image.setMimeType(entity.getMimeType());
        image.setDescription(entity.getDescription());
        image.setUploadedDate(entity.getUploadedDate());
        return image;
    }

    private ImageJpaEntity toEntity(Image image) {
        ImageJpaEntity entity = new ImageJpaEntity();
        entity.setImageId(image.getImageId());
        entity.setUploaderId(image.getUploaderId());
        entity.setUrl(image.getUrl());
        entity.setName(image.getName());
        entity.setSize(image.getSize());
        entity.setMimeType(image.getMimeType());
        entity.setDescription(image.getDescription());
        entity.setUploadedDate(image.getUploadedDate());
        return entity;
    }
}

