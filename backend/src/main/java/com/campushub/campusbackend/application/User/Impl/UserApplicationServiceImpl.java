package com.campushub.campusbackend.application.user.impl;

import com.campushub.campusbackend.application.user.UserApplicationService;
import com.campushub.campusbackend.domain.user.entity.User;
import com.campushub.campusbackend.domain.user.service.UserService;
import com.campushub.campusbackend.interfaces.user.dto.UpdateUserPasswordRequest;
import com.campushub.campusbackend.interfaces.user.dto.UpdateUserProfileRequest;
import com.campushub.campusbackend.interfaces.user.dto.UpdateUserProfileResponse;
import org.springframework.stereotype.Service;

/**
 * 用户应用服务实现，封装资料维护与密码修改流程。
 */
@Service
public class UserApplicationServiceImpl implements UserApplicationService {
    private final UserService userService;

    public UserApplicationServiceImpl(UserService userService) {
        this.userService = userService;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public UpdateUserProfileResponse updateProfile(Long userId, UpdateUserProfileRequest request) {
        User user = userService.updateProfile(userId, request.getNickname(), request.getCampus(), request.getEmail());
        return new UpdateUserProfileResponse(
            user.getUserId(),
            user.getStudentId(),
            user.getNickname(),
            user.getCampus().name(),
            user.getEmail()
        );
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void updatePassword(Long userId, UpdateUserPasswordRequest request) {
        userService.changePassword(
            userId,
            request.getCurrentPassword(),
            request.getNewPassword(),
            request.getConfirmNewPassword()
        );
    }
}
