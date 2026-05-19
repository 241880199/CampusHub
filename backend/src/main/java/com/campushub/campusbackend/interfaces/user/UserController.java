package com.campushub.campusbackend.interfaces.user;

import com.campushub.campusbackend.application.user.dto.request.UpdateUserAvatarRequest;
import com.campushub.campusbackend.application.user.dto.request.UpdateUserPasswordRequest;
import com.campushub.campusbackend.application.user.dto.request.UpdateUserProfileRequest;
import com.campushub.campusbackend.application.user.dto.response.UpdateUserAvatarResponse;
import com.campushub.campusbackend.application.user.dto.response.UpdateUserProfileResponse;
import com.campushub.campusbackend.application.user.dto.response.UserProfileResponse;
import com.campushub.campusbackend.application.user.service.UserApplicationService;
import com.campushub.campusbackend.common.exception.BusinessException;
import com.campushub.campusbackend.common.exception.ErrorCode;
import com.campushub.campusbackend.domain.user.service.TokenService;
import com.campushub.campusbackend.interfaces.common.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户资料接口。
 */
@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserApplicationService userApplicationService;
    private final TokenService tokenService;

    public UserController(UserApplicationService userApplicationService, TokenService tokenService) {
        this.userApplicationService = userApplicationService;
        this.tokenService = tokenService;
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getCurrentUserProfile(
        @RequestHeader(name = "Authorization", required = false) String authorizationHeader
    ) {
        Long currentUserId = requireCurrentUserId(authorizationHeader);
        UserProfileResponse response = userApplicationService.getCurrentUserProfile(currentUserId);
        return ResponseEntity.ok(ApiResponse.success("获取成功", response));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getUserProfile(
        @PathVariable Long userId,
        @RequestHeader(name = "Authorization", required = false) String authorizationHeader
    ) {
        Long currentUserId = requireCurrentUserId(authorizationHeader);
        UserProfileResponse response = userApplicationService.getUserProfile(currentUserId, userId);
        return ResponseEntity.ok(ApiResponse.success("获取成功", response));
    }

    @PutMapping("/{userId}/profile")
    public ResponseEntity<ApiResponse<UpdateUserProfileResponse>> updateUserProfile(
        @PathVariable Long userId,
        @RequestBody UpdateUserProfileRequest request,
        @RequestHeader(name = "Authorization", required = false) String authorizationHeader
    ) {
        Long currentUserId = requireCurrentUserId(authorizationHeader);
        UpdateUserProfileResponse response = userApplicationService.updateUserProfile(currentUserId, userId, request);
        return ResponseEntity.ok(ApiResponse.success("更新成功", response));
    }

    @PutMapping("/{userId}/avatar")
    public ResponseEntity<ApiResponse<UpdateUserAvatarResponse>> updateUserAvatar(
        @PathVariable Long userId,
        @RequestBody UpdateUserAvatarRequest request,
        @RequestHeader(name = "Authorization", required = false) String authorizationHeader
    ) {
        Long currentUserId = requireCurrentUserId(authorizationHeader);
        UpdateUserAvatarResponse response = userApplicationService.updateUserAvatar(currentUserId, userId, request);
        return ResponseEntity.ok(ApiResponse.success("头像更新成功", response));
    }

    @PutMapping("/{userId}/password")
    public ResponseEntity<ApiResponse<Void>> updateUserPassword(
        @PathVariable Long userId,
        @RequestBody UpdateUserPasswordRequest request,
        @RequestHeader(name = "Authorization", required = false) String authorizationHeader
    ) {
        Long currentUserId = requireCurrentUserId(authorizationHeader);
        userApplicationService.updateUserPassword(currentUserId, userId, request);
        return ResponseEntity.ok(ApiResponse.success("密码修改成功", null));
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<ApiResponse<Void>> deleteUserAccount(
        @PathVariable Long userId,
        @RequestHeader(name = "Authorization", required = false) String authorizationHeader
    ) {
        String token = extractToken(authorizationHeader);
        Long currentUserId = requireCurrentUserId(authorizationHeader);
        userApplicationService.deleteUserAccount(currentUserId, userId);
        tokenService.invalidateToken(token);
        return ResponseEntity.ok(ApiResponse.success("账户已注销", null));
    }

    private Long requireCurrentUserId(String authorizationHeader) {
        String token = extractToken(authorizationHeader);
        if (!tokenService.validateToken(token)) {
            throw new BusinessException(ErrorCode.AUTH_TOKEN_INVALID);
        }
        Long currentUserId = tokenService.resolveUserId(token);
        if (currentUserId == null) {
            throw new BusinessException(ErrorCode.AUTH_TOKEN_INVALID);
        }
        return currentUserId;
    }


    private String extractToken(String authorizationHeader) {
        if (authorizationHeader == null || authorizationHeader.isBlank()) {
            throw new BusinessException(ErrorCode.AUTH_TOKEN_MISSING, "认证令牌缺失");
        }

        String prefix = "Bearer ";
        if (authorizationHeader.startsWith(prefix)) {
            return authorizationHeader.substring(prefix.length()).trim();
        }

        return authorizationHeader.trim();
    }
}

