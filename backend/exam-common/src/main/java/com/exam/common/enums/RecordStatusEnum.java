package com.exam.common.enums;

import lombok.Getter;

@Getter
public enum RecordStatusEnum {
    ANSWERING(0, "答题中"),
    SUBMITTED(1, "已提交"),
    GRADED(2, "已批改");

    private final int code;
    private final String name;

    RecordStatusEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }
}