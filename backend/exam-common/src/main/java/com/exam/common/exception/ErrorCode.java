package com.exam.common.exception;

import lombok.Getter;

@Getter
public enum ErrorCode {
    SUCCESS(200, "操作成功"),
    PARAM_ERROR(400, "参数错误"),
    UNAUTHORIZED(401, "未认证"),
    FORBIDDEN(403, "无权限"),
    NOT_FOUND(404, "资源不存在"),
    SERVER_ERROR(500, "服务器内部错误"),

    USER_EXISTS(1001, "用户名已存在"),
    EMAIL_EXISTS(1002, "邮箱已存在"),
    LOGIN_FAILED(1003, "用户名或密码错误"),
    USER_DISABLED(1004, "用户已被禁用"),

    EXAM_NOT_STARTED(2001, "考试未开始"),
    EXAM_ENDED(2002, "考试已结束"),
    EXAM_NO_PERMISSION(2003, "无权参加此考试"),
    EXAM_ALREADY_SUBMITTED(2004, "已提交过试卷"),

    PAPER_NOT_FOUND(3001, "试卷不存在"),
    PAPER_ALREADY_PUBLISHED(3002, "试卷已发布，不可修改"),
    QUESTION_NOT_ENOUGH(3003, "题库题目不足，无法组卷");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}