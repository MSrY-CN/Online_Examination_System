package com.exam.system.service;

import com.exam.system.entity.Statistics;

public interface IStatisticsService {
    void updateStatistics(Long examId);
    Statistics getStatistics(Long examId);
}