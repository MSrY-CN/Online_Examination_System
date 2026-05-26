package com.exam.api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.Valid;
import lombok.Data;
import java.util.List;

@Data
public class ExamSubmitDTO {
    @NotNull(message = "记录ID不能为空")
    private Long recordId;
    @Valid
    private List<AnswerItemDTO> answers;
}
