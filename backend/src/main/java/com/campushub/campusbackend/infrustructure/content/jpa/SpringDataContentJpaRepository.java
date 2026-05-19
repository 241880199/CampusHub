package com.campushub.campusbackend.infrustructure.content.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * Spring Data JPA 内容仓储。
 */
public interface SpringDataContentJpaRepository extends JpaRepository<ContentJpaEntity, Long>, JpaSpecificationExecutor<ContentJpaEntity> {
}

