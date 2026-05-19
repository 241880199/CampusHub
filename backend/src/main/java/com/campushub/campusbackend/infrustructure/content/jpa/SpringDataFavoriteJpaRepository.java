package com.campushub.campusbackend.infrustructure.content.jpa;

import com.campushub.campusbackend.domain.content.enums.ContentType;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data JPA 收藏仓储。
 */
public interface SpringDataFavoriteJpaRepository extends JpaRepository<FavoriteJpaEntity, Long> {

    Optional<FavoriteJpaEntity> findByUserIdAndContentId(Long userId, Long contentId);

    boolean existsByUserIdAndContentId(Long userId, Long contentId);

    Page<FavoriteJpaEntity> findByUserId(Long userId, Pageable pageable);

    Page<FavoriteJpaEntity> findByUserIdAndContentType(Long userId, ContentType contentType, Pageable pageable);

    long countByUserId(Long userId);

    long countByUserIdAndContentType(Long userId, ContentType contentType);

    void deleteByUserIdAndContentId(Long userId, Long contentId);
}

