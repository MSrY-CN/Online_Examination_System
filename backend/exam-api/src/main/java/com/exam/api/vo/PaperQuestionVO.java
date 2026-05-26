package com.exam.api.vo;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class PaperQuestionVO {
    private Long id;
    private Long questionId;
    private String content;
    private String questionContent;
    private Integer type;
    private BigDecimal score;
}
