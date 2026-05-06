package com.nudge.backend.common.exception;

import lombok.Getter;

@Getter
public enum ErrorCode {

    // Auth
    AUTH_FAILED(401, "认证失败"),
    TOKEN_EXPIRED(401, "Token已过期"),
    TOKEN_INVALID(401, "无效Token"),
    ACCESS_DENIED(403, "无权限访问"),
    ACCOUNT_DISABLED(403, "账号已被禁用"),

    // SMS
    SMS_SEND_FAILED(1001, "短信发送失败"),
    SMS_CODE_INVALID(1002, "验证码无效或已过期"),
    SMS_RATE_LIMITED(1003, "发送过于频繁，请稍后再试"),

    // User
    USER_NOT_FOUND(2001, "用户不存在"),
    USER_ALREADY_EXISTS(2002, "用户已存在"),
    ADMIN_NOT_FOUND(2003, "管理员不存在"),
    PASSWORD_WRONG(2004, "密码错误"),
    USERNAME_INVALID(2005, "用户名格式无效，只允许大小写字母和数字，长度3-20位"),
    USERNAME_TAKEN(2006, "用户名已被占用"),
    PASSWORD_EMPTY(2007, "密码不能为空"),
    TYPE_INVALID(2008, "用户类型无效，只允许普通用户(0)和管理员(1)"),
    CANNOT_DELETE_SELF(2009, "不能删除自己的账号"),
    SUPER_ADMIN_REQUIRED(2010, "需要超级管理员权限"),
    OLD_PASSWORD_WRONG(2011, "旧密码错误"),

    // Word
    WORD_NOT_FOUND(3001, "单词不存在"),
    WORD_BOOK_NOT_FOUND(3002, "词书不存在"),
    WORD_DUPLICATE(3003, "单词已存在"),

    // Learning
    SESSION_NOT_FOUND(4001, "学习会话不存在"),
    SESSION_ALREADY_COMPLETED(4002, "会话已完成"),
    NO_WORDS_AVAILABLE(4003, "没有可学习的单词"),
    NO_BOOK_SELECTED(4004, "请先选择词书"),

    // General
    PARAM_INVALID(5001, "参数无效"),
    INTERNAL_ERROR(5000, "服务器内部错误");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
