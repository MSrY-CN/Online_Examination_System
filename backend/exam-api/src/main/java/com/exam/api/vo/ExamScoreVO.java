package com.exam.api.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ExamScoreVO {
    private Long recordId;
    private Long userId;
    private String username;
    private String realName;
    private BigDecimal score;
    private BigDecimal totalScore;
    private LocalDateTime submitTime;
    private Integer status;
}
