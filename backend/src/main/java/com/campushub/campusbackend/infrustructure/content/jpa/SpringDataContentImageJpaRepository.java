package com.campushub.campusbackend.infrustructure.content.jpa;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data JPA 内容图片关联仓储。
 */
public interface SpringDataContentImageJpaRepository extends JpaRepository<ContentImageJpaEntity, Long> {

    List<ContentImageJpaEntity> findByContentIdOrderByDisplayOrderAsc(Long contentId);

    void deleteByContentId(Long contentId);
}

