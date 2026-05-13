package com.exam.api.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ExamDetailVO {
    private Long id;
    private Long paperId;
    private String name;
    private String description;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer duration;
    private Integer status;
}