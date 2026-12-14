package com.example.taskapi.common;

// 错误码统一定义：code 给前端判断，message 给人看
public enum ErrorCode {

    SUCCESS(0, "success"),
    PARAM_INVALID(40001, "参数错误"),
    TITLE_REQUIRED(40002, "标题不能为空"),
    PROJECT_NOT_FOUND(40401, "项目不存在"),
    TASK_NOT_FOUND(40402, "任务不存在"),
    COMMENT_NOT_FOUND(40403, "评论不存在"),
    INTERNAL_ERROR(50000, "服务器内部错误");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
