package com.exam.api.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class ScoreDetailVO {
    private String examName;
    private BigDecimal score;
    private BigDecimal totalScore;
    private Integer correctCount;
    private Integer wrongCount;
    private List<AnswerDetailVO> answers;
}