package com.campushub.campusbackend.application.user.service;

import com.campushub.campusbackend.application.user.dto.request.UpdateUserAvatarRequest;
import com.campushub.campusbackend.application.user.dto.request.UpdateUserPasswordRequest;
import com.campushub.campusbackend.application.user.dto.request.UpdateUserProfileRequest;
import com.campushub.campusbackend.application.user.dto.response.UpdateUserAvatarResponse;
import com.campushub.campusbackend.application.user.dto.response.UpdateUserProfileResponse;
import com.campushub.campusbackend.application.user.dto.response.UserProfileResponse;

/**
 * 用户应用服务接口。
 */
public interface UserApplicationService {

    UserProfileResponse getCurrentUserProfile(Long currentUserId);

    UserProfileResponse getUserProfile(Long currentUserId, Long userId);

    UpdateUserProfileResponse updateUserProfile(Long currentUserId, Long userId, UpdateUserProfileRequest request);

    UpdateUserAvatarResponse updateUserAvatar(Long currentUserId, Long userId, UpdateUserAvatarRequest request);

    void updateUserPassword(Long currentUserId, Long userId, UpdateUserPasswordRequest request);

    void deleteUserAccount(Long currentUserId, Long userId);
}


