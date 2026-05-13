package com.exam.api.vo;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class StatisticsVO {
    private String examName;
    private Integer totalUser;
    private Integer submitUser;
    private BigDecimal maxScore;
    private BigDecimal minScore;
    private BigDecimal avgScore;
    private Integer passCount;
    private BigDecimal passRate;
}