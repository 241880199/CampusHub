package com.campushub.campusbackend.domain.user.repository;

import com.campushub.campusbackend.domain.user.model.User;
import java.util.List;
import java.util.Optional;

/**
 * 用户仓储接口。
 */
@SuppressWarnings("unused")
public interface UserRepository {

	/**
	 * 按学号查询用户。
	 *
	 * @param studentId 学号
	 * @return 用户（存在时）
	 */
	Optional<User> findByStudentId(String studentId);

	/**
	 * 按用户ID查询用户。
	 *
	 * @param userId 用户ID
	 * @return 用户（存在时）
	 */
	@SuppressWarnings("unused")
	Optional<User> findById(Long userId);

	/**
	 * 查询全部用户。
	 *
	 * @return 用户列表
	 */
	@SuppressWarnings("unused")
	List<User> findAll();

	/**
	 * 判断学号是否已存在。
	 *
	 * @param studentId 学号
	 * @return true 表示已存在
	 */
	boolean existsByStudentId(String studentId);

	/**
	 * 保存用户。
	 *
	 * @param user 待保存用户
	 * @return 保存后的用户
	 */
	User save(User user);
}
