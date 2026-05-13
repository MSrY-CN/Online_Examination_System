package com.exam.api.dto;

import lombok.Data;
import java.util.List;

@Data
public class AnswerSaveDTO {
    private Long recordId;
    private List<AnswerItemDTO> answers;
}