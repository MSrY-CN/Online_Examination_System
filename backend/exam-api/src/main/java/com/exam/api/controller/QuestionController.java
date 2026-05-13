package com.exam.api.controller;

import com.exam.api.dto.QuestionDTO;
import com.exam.api.vo.QuestionVO;
import com.exam.common.annotation.RequireRole;
import com.exam.common.common.PageResult;
import com.exam.common.common.PageRequest;
import com.exam.common.common.Result;
import com.exam.system.entity.Question;
import com.exam.system.service.IQuestionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/question")
@Tag(name = "题目管理")
@RequiredArgsConstructor
public class QuestionController {

    private final IQuestionService questionService;

    @GetMapping("/list")
    @RequireRole("admin")
    @Operation(summary = "获取题目列表")
    public Result<PageResult<QuestionVO>> listQuestions(PageRequest pageRequest,
                                                         @RequestParam(required = false) Integer type,
                                                         @RequestParam(required = false) Long categoryId,
                                                         @RequestParam(required = false) Integer difficulty,
                                                         @RequestParam(required = false) String keyword) {
        PageResult<Question> pageResult = questionService.listQuestions(pageRequest, type, categoryId, difficulty, keyword);
        java.util.List<QuestionVO> voList = pageResult.getList().stream().map(q -> {
            QuestionVO vo = new QuestionVO();
            vo.setId(q.getId());
            vo.setContent(q.getContent());
            vo.setType(q.getType());
            vo.setOptions(q.getOptions());
            vo.setAnswer(q.getAnswer());
            vo.setAnalysis(q.getAnalysis());
            vo.setDifficulty(q.getDifficulty());
            vo.setScore(q.getScore());
            vo.setCategoryId(q.getCategoryId());
            vo.setStatus(q.getStatus());
            return vo;
        }).toList();
        PageResult<QuestionVO> result = new PageResult<>(voList, pageResult.getTotal(),
                pageResult.getPageNum(), pageResult.getPageSize());
        return Result.success(result);
    }

    @GetMapping("/{id}")
    @RequireRole("admin")
    @Operation(summary = "获取题目详情")
    public Result<QuestionVO> getQuestion(@PathVariable Long id) {
        Question q = questionService.getQuestionDetail(id);
        QuestionVO vo = new QuestionVO();
        vo.setId(q.getId());
        vo.setContent(q.getContent());
        vo.setType(q.getType());
        vo.setOptions(q.getOptions());
        vo.setAnswer(q.getAnswer());
        vo.setAnalysis(q.getAnalysis());
        vo.setDifficulty(q.getDifficulty());
        vo.setScore(q.getScore());
        vo.setCategoryId(q.getCategoryId());
        vo.setStatus(q.getStatus());
        return Result.success(vo);
    }

    @PostMapping
    @RequireRole("admin")
    @Operation(summary = "新增题目")
    public Result<Void> createQuestion(@RequestBody QuestionDTO dto) {
        Question question = new Question();
        question.setContent(dto.getContent());
        question.setType(dto.getType());
        question.setOptions(dto.getOptions());
        question.setAnswer(dto.getAnswer());
        question.setAnalysis(dto.getAnalysis());
        question.setDifficulty(dto.getDifficulty());
        question.setScore(dto.getScore());
        question.setCategoryId(dto.getCategoryId());
        questionService.createQuestion(question);
        return Result.success();
    }

    @PutMapping("/{id}")
    @RequireRole("admin")
    @Operation(summary = "修改题目")
    public Result<Void> updateQuestion(@PathVariable Long id, @RequestBody QuestionDTO dto) {
        Question question = new Question();
        question.setId(id);
        question.setContent(dto.getContent());
        question.setType(dto.getType());
        question.setOptions(dto.getOptions());
        question.setAnswer(dto.getAnswer());
        question.setAnalysis(dto.getAnalysis());
        question.setDifficulty(dto.getDifficulty());
        question.setScore(dto.getScore());
        question.setCategoryId(dto.getCategoryId());
        questionService.updateQuestion(question);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @RequireRole("admin")
    @Operation(summary = "删除题目")
    public Result<Void> deleteQuestion(@PathVariable Long id) {
        questionService.deleteQuestion(id);
        return Result.success();
    }

    @PostMapping("/import")
    @RequireRole("admin")
    @Operation(summary = "批量导入题目")
    public Result<Void> importQuestions() {
        return Result.success("暂未实现", null);
    }

    @GetMapping("/template")
    @RequireRole("admin")
    @Operation(summary = "导出题目模板")
    public Result<Void> exportTemplate() {
        return Result.success("暂未实现", null);
    }
}