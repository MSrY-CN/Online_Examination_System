package com.exam.api.vo;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class PaperQuestionVO {
    private Long questionId;
    private String questionContent;
    private Integer type;
    private BigDecimal score;
}