package com.exam.system.service;

import lombok.Data;

@Data
public class AnswerItem {
    private Long questionId;
    private String answer;
}