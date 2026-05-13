package com.exam.system.service;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class GenerateRule {
    private Integer type;
    private Integer difficulty;
    private Long categoryId;
    private Integer count;
    private BigDecimal score;
}