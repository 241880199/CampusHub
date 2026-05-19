package com.campushub.campusbackend.application.user.dto.request;

/**
 * 用户头像更新请求。
 */
public class UpdateUserAvatarRequest {
    private String avatarUrl;

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }
}

