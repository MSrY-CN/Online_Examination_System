package com.exam.api.dto;

import lombok.Data;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

@Data
public class QuestionDTO {
    @NotBlank(message = "题目内容不能为空")
    private String content;
    @NotNull(message = "题型不能为空")
    @Min(value = 1, message = "题型不合法")
    @Max(value = 4, message = "题型不合法")
    private Integer type;
    private List<String> options;
    @NotBlank(message = "正确答案不能为空")
    private String answer;
    private String analysis;
    @NotNull(message = "难度不能为空")
    @Min(value = 1, message = "难度不合法")
    @Max(value = 5, message = "难度不合法")
    private Integer difficulty;
    @NotNull(message = "分值不能为空")
    @DecimalMin(value = "0.1", message = "分值必须大于0")
    private BigDecimal score;
    private Long categoryId;
}
