package com.exam.api.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class QuestionBatchDeleteDTO {
    @NotEmpty(message = "题目ID不能为空")
    private List<@NotNull(message = "题目ID不能为空") Long> ids;
}
