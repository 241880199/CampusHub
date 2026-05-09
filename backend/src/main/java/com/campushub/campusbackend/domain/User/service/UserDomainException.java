package com.campushub.campusbackend.domain.user.service;

/**
 * 用户领域异常，包含统一业务错误码。
 */
public class UserDomainException extends RuntimeException {
    private final int code;

    /**
     * 构造领域异常。
     *
     * @param code 业务错误码
     * @param message 错误消息
     */
    public UserDomainException(int code, String message) {
        super(message);
        this.code = code;
    }

    /**
     * 获取业务错误码。
     *
     * @return 错误码
     */
    public int getCode() {
        return code;
    }
}
