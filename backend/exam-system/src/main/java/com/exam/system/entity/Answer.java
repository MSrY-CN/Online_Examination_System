package com.exam.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;

@Data
@TableName("e_answer")
public class Answer {
    private Long id;
    private Long recordId;
    private Long questionId;
    private Integer questionType;
    private String userAnswer;
    private String correctAnswer;
    private Integer isCorrect;
    private BigDecimal score;
    private BigDecimal questionScore;
}