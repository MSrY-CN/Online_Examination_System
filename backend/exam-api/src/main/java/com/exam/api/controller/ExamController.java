package com.exam.api.controller;

import com.exam.api.dto.*;
import com.exam.api.vo.*;
import com.exam.common.annotation.RequireRole;
import com.exam.common.common.PageResult;
import com.exam.common.common.PageRequest;
import com.exam.common.common.Result;
import com.exam.common.security.SecurityUser;
import com.exam.system.entity.*;
import com.exam.system.service.AnswerItem;
import com.exam.system.service.IExamService;
import com.exam.system.service.IPaperService;
import com.exam.system.service.IQuestionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/exam")
@Tag(name = "考试管理")
@RequiredArgsConstructor
public class ExamController {

    private final IExamService examService;
    private final IPaperService paperService;
    private final IQuestionService questionService;

    @GetMapping("/list")
    @RequireRole("admin")
    @Operation(summary = "获取考试列表(管理员)")
    public Result<PageResult<Exam>> listExams(PageRequest pageRequest,
                                                @RequestParam(required = false) String name,
                                                @RequestParam(required = false) Integer status) {
        return Result.success(examService.listExams(pageRequest, name, status));
    }

    @GetMapping("/my")
    @RequireRole("student")
    @Operation(summary = "获取考试列表(学生)")
    public Result<PageResult<MyExamVO>> listMyExams(PageRequest pageRequest,
                                                     @RequestParam(required = false) Integer status) {
        SecurityUser user = ControllerSupport.currentUser();
        PageResult<ExamRecord> pageResult = examService.listMyExamRecords(user.getId(), pageRequest, status);
        List<MyExamVO> voList = pageResult.getList().stream().map(record -> {
            Exam exam = examService.getExamDetail(record.getExamId());
            if (exam == null) {
                return null;
            }
            Paper paper = paperService.getPaperDetail(exam.getPaperId());
            MyExamVO vo = new MyExamVO();
            vo.setId(exam.getId());
            vo.setName(exam.getName());
            vo.setDescription(exam.getDescription());
            vo.setStartTime(exam.getStartTime());
            vo.setEndTime(exam.getEndTime());
            vo.setDuration(exam.getDuration());
            vo.setStatus(exam.getStatus());
            vo.setPaperId(exam.getPaperId());
            vo.setPaperName(paper != null ? paper.getName() : "");
            vo.setTotalScore(paper != null ? paper.getTotalScore() : record.getTotalScore());
            vo.setRecordId(record.getId());
            vo.setRecordStatus(record.getId() == null ? null : record.getStatus());
            vo.setSubmitted(record.getId() != null && record.getStatus() != null && record.getStatus() > 0);
            return vo;
        }).filter(java.util.Objects::nonNull).toList();
        return Result.success(new PageResult<>(voList, pageResult.getTotal(),
                pageResult.getPageNum(), pageResult.getPageSize()));
    }

    @PostMapping
    @RequireRole("admin")
    @Operation(summary = "创建考试")
    public Result<Void> createExam(@Valid @RequestBody ExamDTO dto) {
        validateExamTime(dto);
        Exam exam = new Exam();
        exam.setPaperId(dto.getPaperId());
        exam.setName(dto.getName());
        exam.setDescription(dto.getDescription());
        exam.setStartTime(dto.getStartTime());
        exam.setEndTime(dto.getEndTime());
        exam.setDuration(dto.getDuration());
        examService.createExam(exam, dto.getUserIds());
        return Result.success();
    }

    @PutMapping("/{id}")
    @RequireRole("admin")
    @Operation(summary = "修改考试")
    public Result<Void> updateExam(@PathVariable Long id, @Valid @RequestBody ExamDTO dto) {
        validateExamTime(dto);
        Exam exam = new Exam();
        exam.setId(id);
        exam.setPaperId(dto.getPaperId());
        exam.setName(dto.getName());
        exam.setDescription(dto.getDescription());
        exam.setStartTime(dto.getStartTime());
        exam.setEndTime(dto.getEndTime());
        exam.setDuration(dto.getDuration());
        examService.updateExam(exam, dto.getUserIds());
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @RequireRole("admin")
    @Operation(summary = "删除考试")
    public Result<Void> deleteExam(@PathVariable Long id) {
        examService.deleteExam(id);
        return Result.success();
    }

    @GetMapping("/{id}/detail")
    @Operation(summary = "获取考试详情(学生)")
    public Result<ExamDetailVO> getExamDetail(@PathVariable Long id) {
        SecurityUser user = ControllerSupport.currentUser();
        if (!ControllerSupport.isAdmin(user) && !examService.isExamAssigned(id, user.getId())) {
            throw new com.exam.common.exception.BusinessException(com.exam.common.exception.ErrorCode.FORBIDDEN);
        }
        Exam exam = examService.getExamDetail(id);
        if (exam == null) {
            throw new com.exam.common.exception.BusinessException(com.exam.common.exception.ErrorCode.NOT_FOUND);
        }
        ExamDetailVO vo = new ExamDetailVO();
        vo.setId(exam.getId());
        vo.setPaperId(exam.getPaperId());
        vo.setName(exam.getName());
        vo.setDescription(exam.getDescription());
        vo.setStartTime(exam.getStartTime());
        vo.setEndTime(exam.getEndTime());
        vo.setDuration(exam.getDuration());
        vo.setStatus(exam.getStatus());
        return Result.success(vo);
    }

    @PostMapping("/{id}/start")
    @RequireRole("student")
    @Operation(summary = "开始考试")
    public Result<StartExamVO> startExam(@PathVariable Long id) {
        SecurityUser user = ControllerSupport.currentUser();
        ExamRecord record = examService.startExam(id, user.getId());

        Paper paper = paperService.getPaperDetail(record.getPaperId());
        List<PaperQuestion> paperQuestions = paperService.getPaperQuestions(record.getPaperId());

        PaperBriefVO paperVO = new PaperBriefVO();
        paperVO.setName(paper.getName());
        paperVO.setTotalScore(paper.getTotalScore());
        paperVO.setDuration(paper.getDuration());

        List<ExamQuestionVO> questionVOs = paperQuestions.stream().map(pq -> {
            Question q = questionService.getQuestionDetail(pq.getQuestionId());
            ExamQuestionVO qvo = new ExamQuestionVO();
            qvo.setId(q.getId());
            qvo.setContent(q.getContent());
            qvo.setType(q.getType());
            qvo.setOptions(q.getOptions());
            qvo.setScore(pq.getScore());
            return qvo;
        }).toList();

        StartExamVO vo = new StartExamVO();
        vo.setRecordId(record.getId());
        vo.setPaper(paperVO);
        vo.setQuestions(questionVOs);

        return Result.success(vo);
    }

    @PostMapping("/answer/save")
    @RequireRole("student")
    @Operation(summary = "保存答案")
    public Result<Void> saveAnswer(@Valid @RequestBody AnswerSaveDTO dto) {
        SecurityUser user = ControllerSupport.currentUser();
        examService.saveAnswers(dto.getRecordId(), user.getId(), toAnswerItems(dto.getAnswers()));
        return Result.success();
    }

    @PostMapping("/submit")
    @RequireRole("student")
    @Operation(summary = "提交试卷")
    public Result<java.util.Map<String, Object>> submitExam(@Valid @RequestBody ExamSubmitDTO dto) {
        SecurityUser user = ControllerSupport.currentUser();
        ExamRecord record = examService.submitExam(dto.getRecordId(), user.getId(), toAnswerItems(dto.getAnswers()));
        java.util.Map<String, Object> data = new java.util.HashMap<>();
        data.put("score", record.getScore());
        data.put("totalScore", record.getTotalScore());
        data.put("correctCount", record.getCorrectCount());
        data.put("wrongCount", record.getWrongCount());
        return Result.success("提交成功", data);
    }

    private List<AnswerItem> toAnswerItems(List<AnswerItemDTO> answers) {
        if (answers == null) {
            return List.of();
        }
        return answers.stream().map(a -> {
            AnswerItem item = new AnswerItem();
            item.setQuestionId(a.getQuestionId());
            item.setAnswer(a.getAnswer());
            return item;
        }).toList();
    }

    private void validateExamTime(ExamDTO dto) {
        if (!dto.getEndTime().isAfter(dto.getStartTime())) {
            throw new com.exam.common.exception.BusinessException(com.exam.common.exception.ErrorCode.PARAM_ERROR);
        }
    }
}
