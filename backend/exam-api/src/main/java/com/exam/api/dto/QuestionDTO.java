package com.exam.api.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class QuestionDTO {
    private String content;
    private Integer type;
    private List<String> options;
    private String answer;
    private String analysis;
    private Integer difficulty;
    private BigDecimal score;
    private Long categoryId;
}