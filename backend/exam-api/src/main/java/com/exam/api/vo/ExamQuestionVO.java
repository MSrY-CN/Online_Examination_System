package com.exam.api.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class ExamQuestionVO {
    private Long id;
    private String content;
    private Integer type;
    private List<String> options;
    private BigDecimal score;
}