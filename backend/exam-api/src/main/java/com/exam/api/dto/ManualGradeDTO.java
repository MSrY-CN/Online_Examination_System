package com.exam.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class ManualGradeDTO {
    @NotNull(message = "记录ID不能为空")
    private Long recordId;

    @Valid
    @NotEmpty(message = "批改明细不能为空")
    private List<ManualGradeItemDTO> items;
}
