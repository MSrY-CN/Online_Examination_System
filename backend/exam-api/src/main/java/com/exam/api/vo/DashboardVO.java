package com.exam.api.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class DashboardVO {
    private Integer examCount;
    private Integer userCount;
    private Integer pendingCount;
    private BigDecimal avgScore;
    private List<RecentExamVO> recentExams;
    private List<ScoreDistributionVO> scoreDistribution;
}
