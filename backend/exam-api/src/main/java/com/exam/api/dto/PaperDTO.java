package com.exam.api.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class PaperDTO {
    private String name;
    private String description;
    private Integer duration;
    private BigDecimal passScore;
    private List<PaperQuestionItemDTO> questions;
}