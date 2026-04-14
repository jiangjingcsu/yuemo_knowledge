package com.yuemo.knowledge.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 统一响应码枚举
 */
@Getter
@AllArgsConstructor
public enum ResultCode {

    // 通用状态码 200-999
    SUCCESS(200, "操作成功"),
    ERROR(500, "操作失败"),
    UNAUTHORIZED(401, "未登录或登录已过期"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),
    BAD_REQUEST(400, "请求参数错误"),

    // 用户相关错误码 1000-1999
    USER_NOT_FOUND(1001, "用户不存在"),
    USER_PASSWORD_ERROR(1002, "账号或密码错误"),
    USER_TOKEN_EXPIRED(1003, "登录已过期"),
    USER_TOKEN_INVALID(1004, "Token 无效"),
    USER_ACCOUNT_LOCKED(1005, "账号已被锁定"),
    USER_ACCOUNT_DISABLED(1006, "账号未激活"),
    USER_EMAIL_EXISTS(1007, "邮箱已被注册"),
    USER_USERNAME_EXISTS(1008, "用户名已被占用"),
    USER_CODE_ERROR(1009, "验证码错误"),
    USER_CODE_EXPIRED(1010, "验证码已失效"),

    // 节点相关错误码 2000-2999
    NODE_NOT_FOUND(2001, "节点不存在"),
    NODE_NO_PERMISSION(2002, "无权限操作此节点"),
    NODE_PARENT_NOT_FOUND(2003, "父节点不存在"),
    NODE_DELETE_FAILED(2004, "节点删除失败"),
    NODE_NAME_EXISTS(2005, "节点名称已存在"),

    // 系统相关错误码 3000-3999
    SYSTEM_ERROR(3001, "系统异常"),
    DATABASE_ERROR(3002, "数据库异常"),
    REDIS_ERROR(3003, "Redis 异常"),
    MAIL_SEND_FAILED(3004, "邮件发送失败"),
    FILE_UPLOAD_FAILED(3005, "文件上传失败"),
    FILE_DOWNLOAD_FAILED(3006, "文件下载失败"),

    // 参数校验错误码 4000-4999
    PARAM_VALIDATION_ERROR(4001, "参数校验失败"),
    PARAM_REQUIRED(4002, "缺少必要参数"),
    PARAM_TYPE_ERROR(4003, "参数类型错误"),
    PARAM_LENGTH_ERROR(4004, "参数长度不符合要求");

    /**
     * 错误码
     */
    private final Integer code;

    /**
     * 错误消息
     */
    private final String message;

    /**
     * 根据错误码获取枚举
     */
    public static ResultCode valueOf(Integer code) {
        for (ResultCode value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return SYSTEM_ERROR;
    }
}
