package com.exam.common.enums;

import lombok.Getter;

@Getter
public enum QuestionTypeEnum {
    SINGLE_CHOICE(1, "单选题"),
    MULTI_CHOICE(2, "多选题"),
    JUDGE(3, "判断题"),
    SHORT_ANSWER(4, "简答题");

    private final int code;
    private final String name;

    QuestionTypeEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }
}