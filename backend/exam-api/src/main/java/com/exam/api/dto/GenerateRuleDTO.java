package com.exam.api.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class GenerateRuleDTO {
    private Integer type;
    private Integer difficulty;
    private Long categoryId;
    private Integer count;
    private BigDecimal score;
}