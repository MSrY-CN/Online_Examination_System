package com.exam.system.service;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class DashboardStats {
    private Integer examCount;
    private Integer userCount;
    private Integer pendingCount;
    private BigDecimal avgScore;
    private List<ExamBrief> recentExams;
    private int[] distribution;

    @Data
    public static class ExamBrief {
        private Long id;
        private String name;
        private java.time.LocalDateTime startTime;
        private java.time.LocalDateTime endTime;
        private Integer status;
    }
}
