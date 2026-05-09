package com.campushub.campusbackend.domain.user.repository;

import com.campushub.campusbackend.domain.user.entity.User;

import java.util.Optional;

/**
 * 用户聚合仓储抽象。
 */
public interface UserRepository {
	/**
	 * 按用户 ID 查询。
	 *
	 * @param userId 用户标识
	 * @return 用户可选值
	 */
	Optional<User> findById(Long userId);

	/**
	 * 按学号查询。
	 *
	 * @param studentId 学号
	 * @return 用户可选值
	 */
	Optional<User> findByStudentId(String studentId);

	/**
	 * 判断学号是否已存在。
	 *
	 * @param studentId 学号
	 * @return 是否存在
	 */
	boolean existsByStudentId(String studentId);

	/**
	 * 保存用户实体。
	 *
	 * @param user 用户实体
	 * @return 持久化后的实体
	 */
	User save(User user);

	/**
	 * 生成下一个用户 ID。
	 *
	 * @return 用户 ID
	 */
	Long nextUserId();
}
