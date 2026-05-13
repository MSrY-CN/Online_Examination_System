package com.exam.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("e_statistics")
public class Statistics {
    private Long id;
    private Long examId;
    private Integer totalUser;
    private Integer submitUser;
    private BigDecimal maxScore;
    private BigDecimal minScore;
    private BigDecimal avgScore;
    private Integer passCount;
    private BigDecimal passRate;
    private LocalDateTime updateTime;
}