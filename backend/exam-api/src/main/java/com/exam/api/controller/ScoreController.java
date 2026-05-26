package com.exam.api.controller;

import com.exam.api.vo.*;
import com.exam.api.dto.ManualGradeDTO;
import com.exam.common.annotation.RequireRole;
import com.exam.common.common.PageResult;
import com.exam.common.common.PageRequest;
import com.exam.common.common.Result;
import com.exam.common.security.SecurityUser;
import com.exam.system.entity.*;
import com.exam.system.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/score")
@Tag(name = "成绩管理")
@RequiredArgsConstructor
public class ScoreController {

    private final IScoreService scoreService;
    private final IExamService examService;
    private final IStatisticsService statisticsService;
    private final IAnswerService answerService;
    private final IQuestionService questionService;
    private final IUserService userService;

    @GetMapping("/my")
    @RequireRole("student")
    @Operation(summary = "我的成绩列表")
    public Result<PageResult<ScoreVO>> myScoreList(PageRequest pageRequest) {
        SecurityUser user = ControllerSupport.currentUser();
        PageResult<ExamRecord> pageResult = scoreService.myScoreList(user.getId(), pageRequest);
        List<ScoreVO> voList = pageResult.getList().stream().map(record -> {
            ScoreVO vo = new ScoreVO();
            vo.setId(record.getId());
            Exam exam = examService.getExamDetail(record.getExamId());
            vo.setExamName(exam != null ? exam.getName() : "");
            vo.setScore(record.getScore());
            vo.setTotalScore(record.getTotalScore());
            vo.setSubmitTime(record.getSubmitTime());
            return vo;
        }).toList();
        PageResult<ScoreVO> result = new PageResult<>(voList, pageResult.getTotal(),
                pageResult.getPageNum(), pageResult.getPageSize());
        return Result.success(result);
    }

    @GetMapping("/{recordId}")
    @Operation(summary = "成绩详情")
    public Result<ScoreDetailVO> scoreDetail(@PathVariable Long recordId) {
        SecurityUser user = ControllerSupport.currentUser();
        ExamRecord record = scoreService.getScoreDetail(recordId);
        if (record == null) {
            throw new com.exam.common.exception.BusinessException(com.exam.common.exception.ErrorCode.NOT_FOUND);
        }
        if (!ControllerSupport.isAdmin(user) && !record.getUserId().equals(user.getId())) {
            throw new com.exam.common.exception.BusinessException(com.exam.common.exception.ErrorCode.FORBIDDEN);
        }
        List<Answer> answers = answerService.getAnswersByRecordId(recordId);

        Exam exam = examService.getExamDetail(record.getExamId());

        ScoreDetailVO vo = new ScoreDetailVO();
        vo.setExamName(exam != null ? exam.getName() : "");
        vo.setScore(record.getScore());
        vo.setTotalScore(record.getTotalScore());
        vo.setCorrectCount(record.getCorrectCount());
        vo.setWrongCount(record.getWrongCount());

        List<AnswerDetailVO> answerVOs = answers.stream().map(a -> {
            AnswerDetailVO avo = new AnswerDetailVO();
            Question q = questionService.getQuestionDetail(a.getQuestionId());
            if (q != null) {
                avo.setQuestionContent(q.getContent());
                avo.setType(q.getType());
            }
            avo.setUserAnswer(a.getUserAnswer());
            avo.setCorrectAnswer(a.getCorrectAnswer());
            avo.setIsCorrect(a.getIsCorrect());
            avo.setScore(a.getScore());
            avo.setQuestionScore(a.getQuestionScore());
            return avo;
        }).toList();
        vo.setAnswers(answerVOs);

        return Result.success(vo);
    }

    @GetMapping("/exam/{examId}")
    @RequireRole("admin")
    @Operation(summary = "获取考试成绩列表(管理员)")
    public Result<PageResult<ExamScoreVO>> examScoreList(@PathVariable Long examId, PageRequest pageRequest) {
        PageResult<ExamRecord> pageResult = scoreService.examScoreList(examId, pageRequest);
        List<ExamScoreVO> voList = pageResult.getList().stream().map(record -> {
            ExamScoreVO vo = new ExamScoreVO();
            vo.setRecordId(record.getId());
            vo.setUserId(record.getUserId());
            SysUser user = userService.getUserInfo(record.getUserId());
            if (user != null) {
                vo.setUsername(user.getUsername());
                vo.setRealName(user.getRealName());
            }
            vo.setScore(record.getScore());
            vo.setTotalScore(record.getTotalScore());
            vo.setSubmitTime(record.getSubmitTime());
            vo.setStatus(record.getStatus());
            return vo;
        }).toList();
        return Result.success(new PageResult<>(voList, pageResult.getTotal(),
                pageResult.getPageNum(), pageResult.getPageSize()));
    }

    @GetMapping("/statistics/{examId}")
    @RequireRole("admin")
    @Operation(summary = "考试统计")
    public Result<StatisticsVO> examStatistics(@PathVariable Long examId) {
        Statistics statistics = statisticsService.getStatistics(examId);
        Exam exam = examService.getExamDetail(examId);

        StatisticsVO vo = new StatisticsVO();
        vo.setExamName(exam != null ? exam.getName() : "");
        if (statistics != null) {
            vo.setTotalUser(statistics.getTotalUser());
            vo.setSubmitUser(statistics.getSubmitUser());
            vo.setMaxScore(statistics.getMaxScore());
            vo.setMinScore(statistics.getMinScore());
            vo.setAvgScore(statistics.getAvgScore());
            vo.setPassCount(statistics.getPassCount());
            vo.setPassRate(statistics.getPassRate());
        } else {
            vo.setTotalUser(0);
            vo.setSubmitUser(0);
            vo.setMaxScore(BigDecimal.ZERO);
            vo.setMinScore(BigDecimal.ZERO);
            vo.setAvgScore(BigDecimal.ZERO);
            vo.setPassCount(0);
            vo.setPassRate(BigDecimal.ZERO);
        }
        PageRequest distributionRequest = new PageRequest();
        distributionRequest.setPageSize(10000);
        vo.setScoreDistribution(buildDistribution(scoreService.examScoreList(examId, distributionRequest).getList()));
        return Result.success(vo);
    }

    @PostMapping("/grade")
    @RequireRole("admin")
    @Operation(summary = "人工批改简答题")
    public Result<java.util.Map<String, Object>> gradeShortAnswers(@Valid @RequestBody ManualGradeDTO dto) {
        List<IExamService.GradeItem> items = dto.getItems().stream().map(item -> {
            IExamService.GradeItem gradeItem = new IExamService.GradeItem();
            gradeItem.setQuestionId(item.getQuestionId());
            gradeItem.setScore(item.getScore());
            return gradeItem;
        }).toList();
        ExamRecord record = examService.gradeShortAnswers(dto.getRecordId(), items);
        java.util.Map<String, Object> data = new java.util.HashMap<>();
        data.put("score", record.getScore());
        data.put("totalScore", record.getTotalScore());
        data.put("correctCount", record.getCorrectCount());
        data.put("wrongCount", record.getWrongCount());
        data.put("status", record.getStatus());
        return Result.success("批改成功", data);
    }

    private List<ScoreDistributionVO> buildDistribution(List<ExamRecord> records) {
        int[] counts = new int[5];
        for (ExamRecord record : records) {
            BigDecimal score = record.getScore() == null ? BigDecimal.ZERO : record.getScore();
            int value = score.intValue();
            if (value < 60) {
                counts[0]++;
            } else if (value < 70) {
                counts[1]++;
            } else if (value < 80) {
                counts[2]++;
            } else if (value < 90) {
                counts[3]++;
            } else {
                counts[4]++;
            }
        }
        List<ScoreDistributionVO> distribution = new ArrayList<>();
        distribution.add(new ScoreDistributionVO("0-59", counts[0]));
        distribution.add(new ScoreDistributionVO("60-69", counts[1]));
        distribution.add(new ScoreDistributionVO("70-79", counts[2]));
        distribution.add(new ScoreDistributionVO("80-89", counts[3]));
        distribution.add(new ScoreDistributionVO("90-100", counts[4]));
        return distribution;
    }
}
