package com.exam.api.controller;

import com.exam.api.vo.*;
import com.exam.common.annotation.RequireRole;
import com.exam.common.common.PageResult;
import com.exam.common.common.PageRequest;
import com.exam.common.common.Result;
import com.exam.common.security.SecurityUser;
import com.exam.system.entity.*;
import com.exam.system.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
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

    @GetMapping("/my")
    @RequireRole("student")
    @Operation(summary = "我的成绩列表")
    public Result<PageResult<ScoreVO>> myScoreList(PageRequest pageRequest) {
        SecurityUser user = (SecurityUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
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
        ExamRecord record = scoreService.getScoreDetail(recordId);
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
    public Result<PageResult<ExamRecord>> examScoreList(@PathVariable Long examId, PageRequest pageRequest) {
        return Result.success(scoreService.examScoreList(examId, pageRequest));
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
        }
        return Result.success(vo);
    }
}