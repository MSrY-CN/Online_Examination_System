package com.exam.api.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class StartExamVO {
    private Long recordId;
    private PaperBriefVO paper;
    private List<ExamQuestionVO> questions;
}