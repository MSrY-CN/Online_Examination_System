package com.exam.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.exam.system.entity.Answer;
import com.exam.system.mapper.AnswerMapper;
import com.exam.system.service.AnswerItem;
import com.exam.system.service.IAnswerService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AnswerServiceImpl extends ServiceImpl<AnswerMapper, Answer> implements IAnswerService {

    @Override
    public void saveAnswers(Long recordId, List<AnswerItem> answers) {
        for (AnswerItem item : answers) {
            Answer answer = lambdaQuery()
                    .eq(Answer::getRecordId, recordId)
                    .eq(Answer::getQuestionId, item.getQuestionId())
                    .one();
            if (answer != null) {
                answer.setUserAnswer(item.getAnswer());
                updateById(answer);
            }
        }
    }

    @Override
    public List<Answer> getAnswersByRecordId(Long recordId) {
        return lambdaQuery().eq(Answer::getRecordId, recordId).list();
    }
}