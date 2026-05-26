package com.exam.api.dto;

import lombok.Data;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class GenerateRuleDTO {
    @NotNull(message = "题型不能为空")
    @Min(value = 1, message = "题型不合法")
    @Max(value = 4, message = "题型不合法")
    private Integer type;
    @Min(value = 1, message = "难度不合法")
    @Max(value = 5, message = "难度不合法")
    private Integer difficulty;
    private Long categoryId;
    @NotNull(message = "题目数量不能为空")
    @Min(value = 1, message = "题目数量必须大于0")
    private Integer count;
    @NotNull(message = "分值不能为空")
    @DecimalMin(value = "0.1", message = "分值必须大于0")
    private BigDecimal score;
}
