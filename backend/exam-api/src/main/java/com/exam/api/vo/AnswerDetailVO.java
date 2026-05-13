package com.exam.api.vo;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class AnswerDetailVO {
    private String questionContent;
    private Integer type;
    private String userAnswer;
    private String correctAnswer;
    private Integer isCorrect;
    private BigDecimal score;
    private BigDecimal questionScore;
}