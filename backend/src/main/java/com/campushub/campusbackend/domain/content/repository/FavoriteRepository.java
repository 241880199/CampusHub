package com.campushub.campusbackend.domain.content.repository;

import com.campushub.campusbackend.application.content.dto.request.FavoriteListQuery;
import com.campushub.campusbackend.domain.content.model.Favorite;
import java.util.List;
import java.util.Optional;

/**
 * 收藏仓储接口。
 */
public interface FavoriteRepository {

    Optional<Favorite> findByUserIdAndContentId(Long userId, Long contentId);

    List<Favorite> findByUserId(Long userId, FavoriteListQuery query);

    long countByUserId(Long userId, String contentType);

    void save(Favorite favorite);

    void deleteByUserIdAndContentId(Long userId, Long contentId);

    boolean existsByUserIdAndContentId(Long userId, Long contentId);
}

