package com.exam.api.vo;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class PaperBriefVO {
    private String name;
    private BigDecimal totalScore;
    private Integer duration;
}