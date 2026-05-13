package com.exam.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("e_paper")
public class Paper {
    private Long id;
    private String name;
    private String description;
    private BigDecimal totalScore;
    private Integer duration;
    private BigDecimal passScore;
    private Integer status;
    private Long createBy;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}