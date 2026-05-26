package com.exam.api.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class MyExamVO {
    private Long id;
    private String name;
    private String description;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer duration;
    private Integer status;
    private Long paperId;
    private String paperName;
    private BigDecimal totalScore;
    private Long recordId;
    private Integer recordStatus;
    private Boolean submitted;
}
