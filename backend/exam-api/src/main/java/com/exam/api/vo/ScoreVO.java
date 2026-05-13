package com.exam.api.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ScoreVO {
    private Long id;
    private String examName;
    private BigDecimal score;
    private BigDecimal totalScore;
    private LocalDateTime submitTime;
    private Integer rank;
}