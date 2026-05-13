package com.exam.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.exam.system.entity.Answer;
import java.util.List;

public interface IAnswerService extends IService<Answer> {
    void saveAnswers(Long recordId, List<AnswerItem> answers);
    List<Answer> getAnswersByRecordId(Long recordId);
}