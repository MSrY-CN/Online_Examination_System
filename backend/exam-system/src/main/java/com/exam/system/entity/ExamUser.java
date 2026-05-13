package com.exam.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("e_exam_user")
public class ExamUser {
    private Long examId;
    private Long userId;
}