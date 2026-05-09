package com.campushub.campusbackend.application.user;

import com.campushub.campusbackend.interfaces.user.dto.UpdateUserProfileRequest;
import com.campushub.campusbackend.interfaces.user.dto.UpdateUserProfileResponse;
import com.campushub.campusbackend.interfaces.user.dto.UpdateUserPasswordRequest;

/**
 * 用户资料与账户维护相关应用服务。
 */
public interface UserApplicationService {
    /**
     * 更新用户资料。
     *
     * @param userId 用户标识
     * @param request 更新请求
     * @return 更新后的用户资料
     */
    UpdateUserProfileResponse updateProfile(Long userId, UpdateUserProfileRequest request);

    /**
     * 修改用户密码。
     *
     * @param userId 用户标识
     * @param request 修改密码请求
     */
    void updatePassword(Long userId, UpdateUserPasswordRequest request);
}
