package com.exam.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.exam.common.common.PageResult;
import com.exam.common.common.PageRequest;
import com.exam.system.entity.Question;
import com.exam.system.mapper.QuestionMapper;
import com.exam.system.service.IQuestionService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QuestionServiceImpl extends ServiceImpl<QuestionMapper, Question> implements IQuestionService {

    @Override
    public PageResult<Question> listQuestions(PageRequest pageRequest, Integer type, Long categoryId, Integer difficulty, String keyword) {
        Page<Question> page = new Page<>(pageRequest.getPageNum(), pageRequest.getPageSize());
        LambdaQueryWrapper<Question> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(type != null, Question::getType, type);
        wrapper.eq(categoryId != null, Question::getCategoryId, categoryId);
        wrapper.eq(difficulty != null, Question::getDifficulty, difficulty);
        wrapper.like(keyword != null, Question::getContent, keyword);
        wrapper.eq(Question::getStatus, 1);
        wrapper.orderByDesc(Question::getCreateTime);
        page = baseMapper.selectPage(page, wrapper);
        return new PageResult<>(page.getRecords(), page.getTotal(), pageRequest.getPageNum(), pageRequest.getPageSize());
    }

    @Override
    public Question getQuestionDetail(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    public void createQuestion(Question question) {
        question.setStatus(1);
        baseMapper.insert(question);
    }

    @Override
    public void updateQuestion(Question question) {
        baseMapper.updateById(question);
    }

    @Override
    public void deleteQuestion(Long id) {
        baseMapper.deleteById(id);
    }

    @Override
    public void deleteQuestions(List<Long> ids) {
        baseMapper.deleteBatchIds(ids);
    }

    @Override
    public List<Question> randomSelectByRule(Integer type, Integer difficulty, Long categoryId, Integer count) {
        return baseMapper.randomSelectByRule(type, difficulty, categoryId, count);
    }
}
