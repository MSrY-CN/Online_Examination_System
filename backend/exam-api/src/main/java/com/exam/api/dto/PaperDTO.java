package com.exam.api.dto;

import lombok.Data;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

@Data
public class PaperDTO {
    @NotBlank(message = "试卷名称不能为空")
    private String name;
    private String description;
    @NotNull(message = "考试时长不能为空")
    @Min(value = 1, message = "考试时长必须大于0")
    private Integer duration;
    @DecimalMin(value = "0", message = "及格分数不能小于0")
    private BigDecimal passScore;
    @Valid
    @NotEmpty(message = "试卷题目不能为空")
    private List<PaperQuestionItemDTO> questions;
}
