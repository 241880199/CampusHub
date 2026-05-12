package com.campushub.campusbackend.infrustructure.user.jpa;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data JPA 用户仓储。
 */
public interface SpringDataUserJpaRepository extends JpaRepository<UserJpaEntity, Long> {
    Optional<UserJpaEntity> findByStudentId(String studentId);
    boolean existsByStudentId(String studentId);
}
