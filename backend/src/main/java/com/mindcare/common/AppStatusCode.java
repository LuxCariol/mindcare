package com.mindcare.common;

public enum AppStatusCode implements StatusCode {
    SUCCESS(200, "操作成功"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或token已过期"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),
    CONFLICT(409, "资源冲突"),
    INTERNAL_ERROR(500, "服务器内部错误"),
    USER_EXISTS(1001, "用户已存在"),
    USER_NOT_FOUND(1002, "用户不存在"),
    PASSWORD_ERROR(1003, "密码错误"),
    ACCOUNT_LOCKED(1004, "账号已锁定"),
    OLD_PASSWORD_ERROR(1005, "原密码错误"),
    SESSION_NOT_FOUND(2001, "会话不存在"),
    ASSESSMENT_NOT_FOUND(3001, "测评记录不存在"),
    CRISIS_WARNING(9001, "检测到危机关键词，已触发预警");

    private final int code;
    private final String msg;

    AppStatusCode(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    @Override
    public int getCode() { return code; }

    @Override
    public String getMsg() { return msg; }
}
