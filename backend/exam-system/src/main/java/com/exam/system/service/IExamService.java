package com.exam.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.exam.common.common.PageResult;
import com.exam.common.common.PageRequest;
import com.exam.system.entity.Exam;
import com.exam.system.entity.ExamRecord;
import java.util.List;
import java.math.BigDecimal;

public interface IExamService extends IService<Exam> {
    PageResult<Exam> listExams(PageRequest pageRequest, String name, Integer status);
    PageResult<Exam> listMyExams(Long userId, PageRequest pageRequest);
    PageResult<ExamRecord> listMyExamRecords(Long userId, PageRequest pageRequest, Integer status);
    void createExam(Exam exam, List<Long> userIds);
    void updateExam(Exam exam, List<Long> userIds);
    void deleteExam(Long id);
    Exam getExamDetail(Long id);
    boolean isExamAssigned(Long examId, Long userId);
    ExamRecord startExam(Long examId, Long userId);
    void saveAnswers(Long recordId, Long userId, List<AnswerItem> answers);
    ExamRecord submitExam(Long recordId, Long userId, List<AnswerItem> answers);
    ExamRecord gradeShortAnswers(Long recordId, List<GradeItem> items);

    class GradeItem {
        private Long questionId;
        private BigDecimal score;

        public Long getQuestionId() {
            return questionId;
        }

        public void setQuestionId(Long questionId) {
            this.questionId = questionId;
        }

        public BigDecimal getScore() {
            return score;
        }

        public void setScore(BigDecimal score) {
            this.score = score;
        }
    }
}
