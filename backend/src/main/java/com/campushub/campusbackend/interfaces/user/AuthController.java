package com.campushub.campusbackend.interfaces.user;

import com.campushub.campusbackend.application.user.AuthApplicationService;
import com.campushub.campusbackend.domain.user.service.UserDomainException;
import com.campushub.campusbackend.interfaces.user.dto.ApiResponse;
import com.campushub.campusbackend.interfaces.user.dto.LoginRequest;
import com.campushub.campusbackend.interfaces.user.dto.LoginResponse;
import com.campushub.campusbackend.interfaces.user.dto.RegisterRequest;
import com.campushub.campusbackend.interfaces.user.dto.RegisterResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证接口控制器，提供注册与登录端点。
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {
	private final AuthApplicationService authApplicationService;

	public AuthController(AuthApplicationService authApplicationService) {
		this.authApplicationService = authApplicationService;
	}

	/**
	 * 处理用户注册请求。
	 *
	 * @param request 注册参数
	 * @return 包装后的注册结果
	 */
	@PostMapping("/register")
	public ResponseEntity<ApiResponse<RegisterResponse>> register(@RequestBody RegisterRequest request) {
		try {
			RegisterResponse response = authApplicationService.register(request);
			return ResponseEntity.ok(ApiResponse.success("注册成功", response));
		} catch (UserDomainException ex) {
			return ResponseEntity.ok(ApiResponse.fail(ex.getCode(), ex.getMessage()));
		}
	}

	/**
	 * 处理用户登录请求。
	 *
	 * @param request 登录参数
	 * @return 包装后的登录结果
	 */
	@PostMapping("/login")
	public ResponseEntity<ApiResponse<LoginResponse>> login(@RequestBody LoginRequest request) {
		try {
			LoginResponse response = authApplicationService.login(request);
			return ResponseEntity.ok(ApiResponse.success("登录成功", response));
		} catch (UserDomainException ex) {
			return ResponseEntity.ok(ApiResponse.fail(ex.getCode(), ex.getMessage()));
		}
	}
}
