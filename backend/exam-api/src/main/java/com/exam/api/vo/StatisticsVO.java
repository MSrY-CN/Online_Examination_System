package com.exam.api.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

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
    private List<ScoreDistributionVO> scoreDistribution;
}
