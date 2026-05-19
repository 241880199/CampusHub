package com.campushub.campusbackend.infrustructure.content.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data JPA 资讯点赞仓储。
 */
public interface SpringDataInformationLikeJpaRepository extends JpaRepository<InformationLikeJpaEntity, Long> {

    boolean existsByUserIdAndContentId(Long userId, Long contentId);

    void deleteByUserIdAndContentId(Long userId, Long contentId);

    long countByContentId(Long contentId);
}

