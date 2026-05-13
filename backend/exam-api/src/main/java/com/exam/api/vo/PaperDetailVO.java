package com.exam.api.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class PaperDetailVO {
    private Long id;
    private String name;
    private String description;
    private BigDecimal totalScore;
    private Integer duration;
    private BigDecimal passScore;
    private Integer status;
    private List<PaperQuestionVO> questions;
}