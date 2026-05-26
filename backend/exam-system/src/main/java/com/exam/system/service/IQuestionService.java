package com.exam.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.exam.common.common.PageResult;
import com.exam.common.common.PageRequest;
import com.exam.system.entity.Question;
import java.util.List;

public interface IQuestionService extends IService<Question> {
    PageResult<Question> listQuestions(PageRequest pageRequest, Integer type, Long categoryId, Integer difficulty, String keyword);
    Question getQuestionDetail(Long id);
    void createQuestion(Question question);
    void updateQuestion(Question question);
    void deleteQuestion(Long id);
    void deleteQuestions(List<Long> ids);
    List<Question> randomSelectByRule(Integer type, Integer difficulty, Long categoryId, Integer count);
}
