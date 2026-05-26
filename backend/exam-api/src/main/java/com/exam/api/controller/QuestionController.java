package com.exam.api.controller;

import com.exam.api.dto.QuestionDTO;
import com.exam.api.dto.QuestionBatchDeleteDTO;
import com.exam.api.vo.QuestionImportResultVO;
import com.exam.api.vo.QuestionVO;
import com.exam.common.annotation.RequireRole;
import com.exam.common.common.PageResult;
import com.exam.common.common.PageRequest;
import com.exam.common.common.Result;
import com.exam.system.entity.QCategory;
import com.exam.system.entity.Question;
import com.exam.system.service.ICategoryService;
import com.exam.system.service.IQuestionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/question")
@Tag(name = "题目管理")
@RequiredArgsConstructor
public class QuestionController {

    private final IQuestionService questionService;
    private final ICategoryService categoryService;

    @GetMapping("/list")
    @RequireRole("admin")
    @Operation(summary = "获取题目列表")
    public Result<PageResult<QuestionVO>> listQuestions(PageRequest pageRequest,
                                                         @RequestParam(required = false) Integer type,
                                                         @RequestParam(required = false) Long categoryId,
                                                         @RequestParam(required = false) Integer difficulty,
                                                         @RequestParam(required = false) String keyword) {
        PageResult<Question> pageResult = questionService.listQuestions(pageRequest, type, categoryId, difficulty, keyword);
        java.util.Map<Long, String> categoryNameMap = categoryService.list().stream()
                .collect(java.util.stream.Collectors.toMap(QCategory::getId, QCategory::getName));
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
            vo.setCategoryName(categoryNameMap.get(q.getCategoryId()));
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
        if (q == null) {
            throw new com.exam.common.exception.BusinessException(com.exam.common.exception.ErrorCode.NOT_FOUND);
        }
        return Result.success(toQuestionVO(q));
    }

    @PostMapping
    @RequireRole("admin")
    @Operation(summary = "新增题目")
    public Result<Void> createQuestion(@Valid @RequestBody QuestionDTO dto) {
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
    public Result<Void> updateQuestion(@PathVariable Long id, @Valid @RequestBody QuestionDTO dto) {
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

    @DeleteMapping("/batch")
    @RequireRole("admin")
    @Operation(summary = "批量删除题目")
    public Result<Void> deleteQuestions(@Valid @RequestBody QuestionBatchDeleteDTO dto) {
        questionService.deleteQuestions(dto.getIds());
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
    public Result<QuestionImportResultVO> importQuestions(@RequestParam("file") MultipartFile file) {
        QuestionImportResultVO result = new QuestionImportResultVO();
        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null || isBlank(getString(row, 0))) {
                    continue;
                }
                try {
                    Question question = parseQuestion(row);
                    questionService.createQuestion(question);
                    result.addSuccess();
                } catch (Exception e) {
                    result.addError(i + 1, e.getMessage());
                }
            }
        } catch (Exception e) {
            throw new com.exam.common.exception.BusinessException(com.exam.common.exception.ErrorCode.PARAM_ERROR);
        }
        return Result.success(result);
    }

    @GetMapping("/template")
    @RequireRole("admin")
    @Operation(summary = "导出题目模板")
    public void exportTemplate(HttpServletResponse response) throws java.io.IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("题目导入模板");
            Row header = sheet.createRow(0);
            String[] headers = {"题目内容", "题型", "选项", "正确答案", "解析", "难度", "分值", "分类"};
            for (int i = 0; i < headers.length; i++) {
                header.createCell(i).setCellValue(headers[i]);
                sheet.setColumnWidth(i, 20 * 256);
            }
            Row example = sheet.createRow(1);
            example.createCell(0).setCellValue("示例题目内容");
            example.createCell(1).setCellValue("单选题");
            example.createCell(2).setCellValue("A.选项1;B.选项2;C.选项3;D.选项4");
            example.createCell(3).setCellValue("A");
            example.createCell(4).setCellValue("示例解析");
            example.createCell(5).setCellValue(3);
            example.createCell(6).setCellValue(2.0);
            example.createCell(7).setCellValue("高数");

            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=question-template.xlsx");
            workbook.write(response.getOutputStream());
        }
    }

    private QuestionVO toQuestionVO(Question q) {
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
        if (q.getCategoryId() != null) {
            QCategory category = categoryService.getById(q.getCategoryId());
            if (category != null) {
                vo.setCategoryName(category.getName());
            }
        }
        vo.setStatus(q.getStatus());
        return vo;
    }

    private Question parseQuestion(Row row) {
        Question question = new Question();
        question.setContent(requireString(row, 0, "题目内容不能为空"));
        question.setType(parseType(requireString(row, 1, "题型不能为空")));
        String optionsText = getString(row, 2);
        if (!isBlank(optionsText)) {
            question.setOptions(java.util.Arrays.stream(optionsText.split(";"))
                    .map(String::trim)
                    .filter(s -> !s.isBlank())
                    .toList());
        }
        question.setAnswer(requireString(row, 3, "正确答案不能为空"));
        question.setAnalysis(getString(row, 4));
        question.setDifficulty(parseInteger(getString(row, 5), 3));
        question.setScore(parseBigDecimal(getString(row, 6), java.math.BigDecimal.valueOf(2)));
        String category = getString(row, 7);
        if (!isBlank(category)) {
            question.setCategoryId(resolveCategoryId(category));
        }
        return question;
    }

    private Long resolveCategoryId(String value) {
        String trimmed = value.trim();
        if (trimmed.matches("\\d+(\\.0+)?")) {
            Long id = Long.valueOf(trimmed.replaceFirst("\\.0+$", ""));
            if (categoryService.getById(id) == null) {
                throw new IllegalArgumentException("分类不存在：" + value);
            }
            return id;
        }
        QCategory category = categoryService.lambdaQuery()
                .eq(QCategory::getName, trimmed)
                .one();
        if (category == null) {
            throw new IllegalArgumentException("分类不存在：" + value);
        }
        return category.getId();
    }

    private Integer parseType(String value) {
        return switch (value.trim()) {
            case "1", "单选题" -> 1;
            case "2", "多选题" -> 2;
            case "3", "判断题" -> 3;
            case "4", "简答题" -> 4;
            default -> throw new IllegalArgumentException("题型不合法");
        };
    }

    private String requireString(Row row, int cellIndex, String message) {
        String value = getString(row, cellIndex);
        if (isBlank(value)) {
            throw new IllegalArgumentException(message);
        }
        return value;
    }

    private String getString(Row row, int cellIndex) {
        Cell cell = row.getCell(cellIndex);
        if (cell == null) {
            return "";
        }
        DataFormatter formatter = new DataFormatter();
        return formatter.formatCellValue(cell).trim();
    }

    private Integer parseInteger(String value, Integer defaultValue) {
        if (isBlank(value)) {
            return defaultValue;
        }
        return Integer.valueOf(value.replace(".0", ""));
    }

    private java.math.BigDecimal parseBigDecimal(String value, java.math.BigDecimal defaultValue) {
        if (isBlank(value)) {
            return defaultValue;
        }
        return new java.math.BigDecimal(value);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
