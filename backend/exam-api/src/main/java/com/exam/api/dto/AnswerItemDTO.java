package com.exam.api.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;

@Data
public class AnswerItemDTO {
    @NotNull(message = "题目ID不能为空")
    private Long questionId;
    private String answer;
}
