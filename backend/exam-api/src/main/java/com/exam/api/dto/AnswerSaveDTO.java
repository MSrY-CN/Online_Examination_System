package com.exam.api.dto;

import lombok.Data;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;

@Data
public class AnswerSaveDTO {
    @NotNull(message = "记录ID不能为空")
    private Long recordId;
    @Valid
    private List<AnswerItemDTO> answers;
}
