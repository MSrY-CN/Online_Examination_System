package com.exam.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;

@Data
@TableName("e_paper_question")
public class PaperQuestion {
    private Long paperId;
    private Long questionId;
    private Integer sort;
    private BigDecimal score;
}