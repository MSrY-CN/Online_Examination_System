package com.exam.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.exam.system.entity.ExamRecord;
import com.exam.system.entity.Answer;

public interface IExamRecordService extends IService<ExamRecord> {
    ExamRecord getRecord(Long id);
    ExamRecord getRecordByExamAndUser(Long examId, Long userId);
}