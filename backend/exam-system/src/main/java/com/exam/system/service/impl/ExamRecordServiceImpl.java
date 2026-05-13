package com.exam.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.exam.system.entity.ExamRecord;
import com.exam.system.mapper.ExamRecordMapper;
import com.exam.system.service.IExamRecordService;
import org.springframework.stereotype.Service;

@Service
public class ExamRecordServiceImpl extends ServiceImpl<ExamRecordMapper, ExamRecord> implements IExamRecordService {

    @Override
    public ExamRecord getRecord(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    public ExamRecord getRecordByExamAndUser(Long examId, Long userId) {
        return lambdaQuery()
                .eq(ExamRecord::getExamId, examId)
                .eq(ExamRecord::getUserId, userId)
                .one();
    }
}