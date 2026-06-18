package com.exam.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.exam.system.entity.Exam;
import com.exam.system.entity.ExamRecord;
import com.exam.system.mapper.ExamMapper;
import com.exam.system.mapper.ExamRecordMapper;
import com.exam.system.service.DashboardStats;
import com.exam.system.service.IDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements IDashboardService {

    private final ExamMapper examMapper;
    private final ExamRecordMapper examRecordMapper;

    @Override
    public DashboardStats getDashboardStats() {
        DashboardStats stats = new DashboardStats();

        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = LocalDate.now().atTime(LocalTime.MAX);

        // 今日考试数
        Long examCount = examMapper.selectCount(
                new LambdaQueryWrapper<Exam>()
                        .ge(Exam::getStartTime, todayStart)
                        .le(Exam::getStartTime, todayEnd)
        );
        stats.setExamCount(examCount.intValue());

        // 今日参考人数
        Long userCount = examRecordMapper.selectCount(
                new LambdaQueryWrapper<ExamRecord>()
                        .ge(ExamRecord::getSubmitTime, todayStart)
                        .le(ExamRecord::getSubmitTime, todayEnd)
        );
        stats.setUserCount(userCount.intValue());

        // 待阅卷数（status=1 已提交待批改）
        Long pendingCount = examRecordMapper.selectCount(
                new LambdaQueryWrapper<ExamRecord>()
                        .eq(ExamRecord::getStatus, 1)
        );
        stats.setPendingCount(pendingCount.intValue());

        // 平均分（status=1 或 2 的已提交记录）
        List<ExamRecord> gradedRecords = examRecordMapper.selectList(
                new LambdaQueryWrapper<ExamRecord>()
                        .select(ExamRecord::getScore)
                        .in(ExamRecord::getStatus, 1, 2)
        );
        if (gradedRecords.isEmpty()) {
            stats.setAvgScore(BigDecimal.ZERO);
        } else {
            BigDecimal total = gradedRecords.stream()
                    .map(r -> r.getScore() == null ? BigDecimal.ZERO : r.getScore())
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            stats.setAvgScore(total.divide(BigDecimal.valueOf(gradedRecords.size()), 1, RoundingMode.HALF_UP));
        }

        // 近期考试（最近5条）
        List<Exam> recentExams = examMapper.selectList(
                new LambdaQueryWrapper<Exam>()
                        .orderByDesc(Exam::getStartTime)
                        .last("LIMIT 5")
        );
        LocalDateTime now = LocalDateTime.now();
        stats.setRecentExams(recentExams.stream().map(e -> {
            DashboardStats.ExamBrief brief = new DashboardStats.ExamBrief();
            brief.setId(e.getId());
            brief.setName(e.getName());
            brief.setStartTime(e.getStartTime());
            brief.setEndTime(e.getEndTime());
            // 根据当前时间动态计算状态
            if (now.isBefore(e.getStartTime())) {
                brief.setStatus(0); // 未开始
            } else if (now.isAfter(e.getEndTime())) {
                brief.setStatus(2); // 已结束
            } else {
                brief.setStatus(1); // 进行中
            }
            return brief;
        }).toList());

        // 成绩分布（所有已提交记录）
        List<ExamRecord> allGraded = examRecordMapper.selectList(
                new LambdaQueryWrapper<ExamRecord>()
                        .select(ExamRecord::getScore)
                        .in(ExamRecord::getStatus, 1, 2)
        );
        int[] counts = new int[5];
        for (ExamRecord record : allGraded) {
            BigDecimal score = record.getScore() == null ? BigDecimal.ZERO : record.getScore();
            int value = score.intValue();
            if (value < 60) counts[0]++;
            else if (value < 70) counts[1]++;
            else if (value < 80) counts[2]++;
            else if (value < 90) counts[3]++;
            else counts[4]++;
        }
        stats.setDistribution(counts);

        return stats;
    }
}
