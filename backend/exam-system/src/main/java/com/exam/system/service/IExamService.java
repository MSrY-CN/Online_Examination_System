package com.exam.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.exam.common.common.PageResult;
import com.exam.common.common.PageRequest;
import com.exam.system.entity.Exam;
import com.exam.system.entity.ExamRecord;
import java.util.List;

public interface IExamService extends IService<Exam> {
    PageResult<Exam> listExams(PageRequest pageRequest, String name, Integer status);
    PageResult<Exam> listMyExams(Long userId, PageRequest pageRequest);
    void createExam(Exam exam, List<Long> userIds);
    void updateExam(Exam exam, List<Long> userIds);
    void deleteExam(Long id);
    Exam getExamDetail(Long id);
    ExamRecord startExam(Long examId, Long userId);
    void saveAnswers(Long recordId, List<AnswerItem> answers);
    ExamRecord submitExam(Long recordId);
}