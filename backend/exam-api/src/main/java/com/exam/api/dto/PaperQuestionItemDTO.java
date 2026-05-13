package com.exam.api.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class PaperQuestionItemDTO {
    private Long questionId;
    private BigDecimal score;
}