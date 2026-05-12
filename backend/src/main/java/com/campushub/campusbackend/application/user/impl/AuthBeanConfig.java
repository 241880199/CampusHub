package com.campushub.campusbackend.application.user.impl;

import com.campushub.campusbackend.domain.user.repository.UserRepository;
import com.campushub.campusbackend.domain.user.service.AuthService;
import com.campushub.campusbackend.domain.user.service.PasswordService;
import com.campushub.campusbackend.domain.user.service.TokenService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 认证相关 Bean 配置。
 */
@Configuration
public class AuthBeanConfig {

    @Bean
    public AuthService authService(
        UserRepository userRepository,
        PasswordService passwordService,
        TokenService tokenService
    ) {
        return new AuthService(userRepository, passwordService, tokenService);
    }
}
