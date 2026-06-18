package com.exam.api.controller;

import com.exam.api.vo.DashboardVO;
import com.exam.api.vo.RecentExamVO;
import com.exam.api.vo.ScoreDistributionVO;
import com.exam.common.annotation.RequireRole;
import com.exam.common.common.Result;
import com.exam.system.service.DashboardStats;
import com.exam.system.service.IDashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@Tag(name = "仪表盘")
@RequiredArgsConstructor
public class DashboardController {

    private final IDashboardService dashboardService;

    @GetMapping("/stats")
    @RequireRole("admin")
    @Operation(summary = "获取仪表盘统计数据")
    public Result<DashboardVO> getStats() {
        DashboardStats stats = dashboardService.getDashboardStats();

        DashboardVO vo = new DashboardVO();
        vo.setExamCount(stats.getExamCount());
        vo.setUserCount(stats.getUserCount());
        vo.setPendingCount(stats.getPendingCount());
        vo.setAvgScore(stats.getAvgScore());

        // 转换近期考试
        List<RecentExamVO> recentExams = stats.getRecentExams().stream().map(e -> {
            RecentExamVO examVO = new RecentExamVO();
            examVO.setId(e.getId());
            examVO.setName(e.getName());
            examVO.setStartTime(e.getStartTime());
            examVO.setEndTime(e.getEndTime());
            examVO.setStatus(e.getStatus());
            return examVO;
        }).toList();
        vo.setRecentExams(recentExams);

        // 转换成绩分布
        int[] d = stats.getDistribution();
        List<ScoreDistributionVO> distribution = new ArrayList<>();
        String[] ranges = {"0-59", "60-69", "70-79", "80-89", "90-100"};
        for (int i = 0; i < ranges.length; i++) {
            distribution.add(new ScoreDistributionVO(ranges[i], d[i]));
        }
        vo.setScoreDistribution(distribution);

        return Result.success(vo);
    }
}
