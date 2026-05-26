package com.exam.api.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class QuestionVO {
    private Long id;
    private String content;
    private Integer type;
    private List<String> options;
    private String answer;
    private String analysis;
    private Integer difficulty;
    private BigDecimal score;
    private Long categoryId;
    private String categoryName;
    private Integer status;
}
