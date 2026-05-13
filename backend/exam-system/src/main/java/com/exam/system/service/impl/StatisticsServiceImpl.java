package com.exam.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.exam.system.entity.Statistics;
import com.exam.system.mapper.StatisticsMapper;
import com.exam.system.service.IStatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements IStatisticsService {

    private final StatisticsMapper statisticsMapper;

    @Override
    public void updateStatistics(Long examId) {
    }

    @Override
    public Statistics getStatistics(Long examId) {
        return statisticsMapper.selectOne(
                new LambdaQueryWrapper<Statistics>().eq(Statistics::getExamId, examId));
    }
}