package com.exam.api.dto;

import lombok.Data;

@Data
public class AnswerItemDTO {
    private Long questionId;
    private String answer;
}