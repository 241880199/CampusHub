package com.campushub.campusbackend.interfaces.user;

import com.campushub.campusbackend.application.user.UserApplicationService;
import com.campushub.campusbackend.domain.user.service.UserDomainException;
import com.campushub.campusbackend.interfaces.user.dto.ApiResponse;
import com.campushub.campusbackend.interfaces.user.dto.UpdateUserPasswordRequest;
import com.campushub.campusbackend.interfaces.user.dto.UpdateUserProfileRequest;
import com.campushub.campusbackend.interfaces.user.dto.UpdateUserProfileResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户资料管理控制器，提供资料修改与密码修改端点。
 */
@RestController
@RequestMapping("/api/users")
public class UserController {
	private final UserApplicationService userApplicationService;

	public UserController(UserApplicationService userApplicationService) {
		this.userApplicationService = userApplicationService;
	}

	/**
	 * 更新用户资料。
	 *
	 * @param userId 用户标识
	 * @param request 资料更新参数
	 * @return 包装后的资料信息
	 */
	@PutMapping("/{userId}/profile")
	public ResponseEntity<ApiResponse<UpdateUserProfileResponse>> updateProfile(
		@PathVariable Long userId,
		@RequestBody UpdateUserProfileRequest request) {
		try {
			UpdateUserProfileResponse response = userApplicationService.updateProfile(userId, request);
			return ResponseEntity.ok(ApiResponse.success("更新成功", response));
		} catch (UserDomainException ex) {
			return ResponseEntity.ok(ApiResponse.fail(ex.getCode(), ex.getMessage()));
		}
	}

	/**
	 * 修改用户密码。
	 *
	 * @param userId 用户标识
	 * @param request 密码更新参数
	 * @return 通用响应
	 */
	@PutMapping("/{userId}/password")
	public ResponseEntity<ApiResponse<Object>> updatePassword(
		@PathVariable Long userId,
		@RequestBody UpdateUserPasswordRequest request) {
		try {
			userApplicationService.updatePassword(userId, request);
			return ResponseEntity.ok(ApiResponse.success("密码修改成功", null));
		} catch (UserDomainException ex) {
			return ResponseEntity.ok(ApiResponse.fail(ex.getCode(), ex.getMessage()));
		}
	}
}
