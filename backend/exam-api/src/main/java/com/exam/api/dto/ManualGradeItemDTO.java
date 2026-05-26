package com.exam.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ManualGradeItemDTO {
    @NotNull(message = "题目ID不能为空")
    private Long questionId;

    @NotNull(message = "得分不能为空")
    @DecimalMin(value = "0", message = "得分不能小于0")
    private BigDecimal score;

    private String comment;
}
