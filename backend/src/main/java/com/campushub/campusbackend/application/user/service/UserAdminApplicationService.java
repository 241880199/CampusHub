package com.campushub.campusbackend.application.user.service;

import com.campushub.campusbackend.application.user.dto.request.AdminUserListQuery;
import com.campushub.campusbackend.application.user.dto.request.UpdateUserStatusRequest;
import com.campushub.campusbackend.application.user.dto.response.AdminUserPageResponse;
import com.campushub.campusbackend.application.user.dto.response.UpdateUserStatusResponse;

/**
 * 用户管理应用服务接口。
 */
public interface UserAdminApplicationService {

    AdminUserPageResponse listUsers(AdminUserListQuery query, Long adminId);

    UpdateUserStatusResponse updateUserStatus(Long userId, UpdateUserStatusRequest request, Long adminId);
}

