package com.exam.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("e_exam_record")
public class ExamRecord {
    private Long id;
    private Long examId;
    private Long userId;
    private Long paperId;
    private BigDecimal score;
    private BigDecimal totalScore;
    private Integer correctCount;
    private Integer wrongCount;
    private Integer status;
    private LocalDateTime startTime;
    private LocalDateTime submitTime;
}