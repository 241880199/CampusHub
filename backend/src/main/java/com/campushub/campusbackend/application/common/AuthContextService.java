package com.campushub.campusbackend.application.common;

import com.campushub.campusbackend.common.exception.BusinessException;
import com.campushub.campusbackend.common.exception.ErrorCode;
import com.campushub.campusbackend.domain.user.enums.Identity;
import com.campushub.campusbackend.domain.user.model.User;
import com.campushub.campusbackend.domain.user.repository.UserRepository;
import com.campushub.campusbackend.domain.user.service.TokenService;
import java.util.Objects;
import org.springframework.stereotype.Service;

/**
 * 认证上下文解析服务。
 */
@Service
public class AuthContextService {
    private final TokenService tokenService;
    private final UserRepository userRepository;

    public AuthContextService(TokenService tokenService, UserRepository userRepository) {
        this.tokenService = Objects.requireNonNull(tokenService, "tokenService cannot be null");
        this.userRepository = Objects.requireNonNull(userRepository, "userRepository cannot be null");
    }

    public AuthContext resolve(String authorizationHeader) {
        String token = extractToken(authorizationHeader);
        if (!tokenService.validateToken(token)) {
            throw new BusinessException(ErrorCode.AUTH_TOKEN_INVALID);
        }
        Long userId = tokenService.resolveUserId(token);
        if (userId == null) {
            throw new BusinessException(ErrorCode.AUTH_TOKEN_INVALID);
        }
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        String studentId = tokenService.resolveStudentId(token);
        if (studentId == null || studentId.isBlank()) {
            studentId = user.getStudentId();
        }
        Identity identity = user.getIdentity();
        return new AuthContext(userId, studentId, identity);
    }

    public String extractToken(String authorizationHeader) {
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

