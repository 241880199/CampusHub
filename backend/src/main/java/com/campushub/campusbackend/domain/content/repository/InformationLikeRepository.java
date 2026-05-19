package com.campushub.campusbackend.domain.content.repository;

/**
 * 资讯点赞仓储接口。
 */
public interface InformationLikeRepository {

    boolean existsByUserIdAndContentId(Long userId, Long contentId);

    void save(Long userId, Long contentId);

    void deleteByUserIdAndContentId(Long userId, Long contentId);

    long countByContentId(Long contentId);
}

