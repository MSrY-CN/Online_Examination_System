package com.exam.common.enums;

import lombok.Getter;

@Getter
public enum ExamStatusEnum {
    NOT_STARTED(0, "未开始"),
    IN_PROGRESS(1, "进行中"),
    ENDED(2, "已结束");

    private final int code;
    private final String name;

    ExamStatusEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }
}