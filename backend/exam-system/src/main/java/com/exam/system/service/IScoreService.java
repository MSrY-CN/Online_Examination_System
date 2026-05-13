package com.exam.system.service;

import com.exam.common.common.PageResult;
import com.exam.common.common.PageRequest;
import com.exam.system.entity.ExamRecord;

public interface IScoreService {
    PageResult<ExamRecord> myScoreList(Long userId, PageRequest pageRequest);
    ExamRecord getScoreDetail(Long recordId);
    PageResult<ExamRecord> examScoreList(Long examId, PageRequest pageRequest);
}