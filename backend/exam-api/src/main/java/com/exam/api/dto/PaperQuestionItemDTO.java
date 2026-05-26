package com.exam.api.dto;

import lombok.Data;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class PaperQuestionItemDTO {
    @NotNull(message = "题目ID不能为空")
    private Long questionId;
    @NotNull(message = "题目分值不能为空")
    @DecimalMin(value = "0.1", message = "题目分值必须大于0")
    private BigDecimal score;
}
