package com.exam.api.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ExamSubmitDTO {
    @NotNull(message = "记录ID不能为空")
    private Long recordId;
}