package com.exam.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.exam.common.common.PageResult;
import com.exam.common.common.PageRequest;
import com.exam.system.entity.ExamRecord;
import com.exam.system.mapper.ExamRecordMapper;
import com.exam.system.mapper.ExamMapper;
import com.exam.system.service.IScoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ScoreServiceImpl implements IScoreService {

    private final ExamRecordMapper examRecordMapper;
    private final ExamMapper examMapper;

    @Override
    public PageResult<ExamRecord> myScoreList(Long userId, PageRequest pageRequest) {
        Page<ExamRecord> page = new Page<>(pageRequest.getPageNum(), pageRequest.getPageSize());
        LambdaQueryWrapper<ExamRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExamRecord::getUserId, userId);
        wrapper.in(ExamRecord::getStatus, 1, 2);
        wrapper.orderByDesc(ExamRecord::getSubmitTime);
        examRecordMapper.selectPage(page, wrapper);
        return new PageResult<>(page.getRecords(), page.getTotal(), pageRequest.getPageNum(), pageRequest.getPageSize());
    }

    @Override
    public ExamRecord getScoreDetail(Long recordId) {
        return examRecordMapper.selectById(recordId);
    }

    @Override
    public PageResult<ExamRecord> examScoreList(Long examId, PageRequest pageRequest) {
        Page<ExamRecord> page = new Page<>(pageRequest.getPageNum(), pageRequest.getPageSize());
        LambdaQueryWrapper<ExamRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExamRecord::getExamId, examId);
        wrapper.in(ExamRecord::getStatus, 1, 2);
        wrapper.orderByDesc(ExamRecord::getScore);
        examRecordMapper.selectPage(page, wrapper);
        return new PageResult<>(page.getRecords(), page.getTotal(), pageRequest.getPageNum(), pageRequest.getPageSize());
    }
}