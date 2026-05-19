package com.campushub.campusbackend.infrustructure.user.persistence;

import com.campushub.campusbackend.domain.user.model.User;
import com.campushub.campusbackend.domain.user.repository.UserRepository;
import com.campushub.campusbackend.infrustructure.user.jpa.SpringDataUserJpaRepository;
import com.campushub.campusbackend.infrustructure.user.jpa.UserJpaEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

/**
 * 基于 Spring Data JPA 的用户仓储实现。
 */
@Repository
@Primary
public class MysqlUserRepository implements UserRepository {
    private final SpringDataUserJpaRepository jpaRepository;

    public MysqlUserRepository(SpringDataUserJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<User> findByStudentId(String studentId) {
        return jpaRepository.findByStudentId(studentId).map(this::toDomain);
    }

    @Override
    public Optional<User> findById(Long userId) {
        return jpaRepository.findById(userId).map(this::toDomain);
    }

    @Override
    public List<User> findAll() {
        return jpaRepository.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public boolean existsByStudentId(String studentId) {
        return jpaRepository.existsByStudentId(studentId);
    }

    @Override
    public User save(User user) {
        UserJpaEntity saved = jpaRepository.save(toEntity(user));
        return toDomain(saved);
    }

    private User toDomain(UserJpaEntity entity) {
        User user = new User();
        user.setUserId(entity.getUserId());
        user.setStudentId(entity.getStudentId());
        user.setPasswordHash(entity.getPasswordHash());
        user.setNickname(entity.getNickname());
        user.setCampus(entity.getCampus());
        user.setEmail(entity.getEmail());
        user.setRegistrationDate(entity.getRegistrationDate());
        user.setLastLoginDate(entity.getLastLoginDate());
        user.setUpdatedDate(entity.getUpdatedDate());
        user.setIdentity(entity.getIdentity());
        user.setStatus(entity.getStatus());
        return user;
    }

    private UserJpaEntity toEntity(User user) {
        UserJpaEntity entity = new UserJpaEntity();
        entity.setUserId(user.getUserId());
        entity.setStudentId(user.getStudentId());
        entity.setPasswordHash(user.getPasswordHash());
        entity.setNickname(user.getNickname());
        entity.setCampus(user.getCampus());
        entity.setEmail(user.getEmail());
        entity.setRegistrationDate(user.getRegistrationDate());
        entity.setLastLoginDate(user.getLastLoginDate());
        entity.setUpdatedDate(user.getUpdatedDate());
        entity.setIdentity(user.getIdentity());
        entity.setStatus(user.getStatus());
        return entity;
    }
}
