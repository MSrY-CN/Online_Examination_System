package com.exam.api.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class RecentExamVO {
    private Long id;
    private String name;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer status;
}
