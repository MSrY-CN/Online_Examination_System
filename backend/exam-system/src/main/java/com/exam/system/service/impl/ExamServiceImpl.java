package com.exam.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.exam.common.common.PageResult;
import com.exam.common.common.PageRequest;
import com.exam.common.exception.BusinessException;
import com.exam.common.exception.ErrorCode;
import com.exam.system.entity.*;
import com.exam.system.mapper.*;
import com.exam.system.service.AnswerItem;
import com.exam.system.service.IExamService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ExamServiceImpl extends ServiceImpl<ExamMapper, Exam> implements IExamService {

    private final ExamUserMapper examUserMapper;
    private final ExamRecordMapper examRecordMapper;
    private final AnswerMapper answerMapper;
    private final PaperMapper paperMapper;
    private final PaperQuestionMapper paperQuestionMapper;
    private final QuestionMapper questionMapper;
    private final StatisticsMapper statisticsMapper;

    @Override
    public PageResult<Exam> listExams(PageRequest pageRequest, String name, Integer status) {
        Page<Exam> page = new Page<>(pageRequest.getPageNum(), pageRequest.getPageSize());
        LambdaQueryWrapper<Exam> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(name != null, Exam::getName, name);
        wrapper.eq(status != null, Exam::getStatus, status);
        wrapper.orderByDesc(Exam::getCreateTime);
        page = baseMapper.selectPage(page, wrapper);
        return new PageResult<>(page.getRecords(), page.getTotal(), pageRequest.getPageNum(), pageRequest.getPageSize());
    }

    @Override
    public PageResult<Exam> listMyExams(Long userId, PageRequest pageRequest) {
        List<ExamUser> examUsers = examUserMapper.selectList(
                new LambdaQueryWrapper<ExamUser>().eq(ExamUser::getUserId, userId));
        if (examUsers.isEmpty()) {
            return new PageResult<>(List.of(), 0, pageRequest.getPageNum(), pageRequest.getPageSize());
        }
        List<Long> examIds = examUsers.stream().map(ExamUser::getExamId).toList();

        Page<Exam> page = new Page<>(pageRequest.getPageNum(), pageRequest.getPageSize());
        LambdaQueryWrapper<Exam> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Exam::getId, examIds);
        wrapper.orderByDesc(Exam::getStartTime);
        page = baseMapper.selectPage(page, wrapper);
        return new PageResult<>(page.getRecords(), page.getTotal(), pageRequest.getPageNum(), pageRequest.getPageSize());
    }

    @Override
    @Transactional
    public void createExam(Exam exam, List<Long> userIds) {
        baseMapper.insert(exam);
        if (userIds != null) {
            for (Long userId : userIds) {
                ExamUser examUser = new ExamUser();
                examUser.setExamId(exam.getId());
                examUser.setUserId(userId);
                examUserMapper.insert(examUser);
            }
        }
    }

    @Override
    @Transactional
    public void updateExam(Exam exam, List<Long> userIds) {
        baseMapper.updateById(exam);
        if (userIds != null) {
            examUserMapper.delete(new LambdaQueryWrapper<ExamUser>().eq(ExamUser::getExamId, exam.getId()));
            for (Long userId : userIds) {
                ExamUser examUser = new ExamUser();
                examUser.setExamId(exam.getId());
                examUser.setUserId(userId);
                examUserMapper.insert(examUser);
            }
        }
    }

    @Override
    @Transactional
    public void deleteExam(Long id) {
        baseMapper.deleteById(id);
        examUserMapper.delete(new LambdaQueryWrapper<ExamUser>().eq(ExamUser::getExamId, id));
    }

    @Override
    public Exam getExamDetail(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    @Transactional
    public ExamRecord startExam(Long examId, Long userId) {
        Exam exam = baseMapper.selectById(examId);
        if (exam == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }

        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(exam.getStartTime())) {
            throw new BusinessException(ErrorCode.EXAM_NOT_STARTED);
        }
        if (now.isAfter(exam.getEndTime())) {
            throw new BusinessException(ErrorCode.EXAM_ENDED);
        }

        ExamUser examUser = examUserMapper.selectOne(
                new LambdaQueryWrapper<ExamUser>()
                        .eq(ExamUser::getExamId, examId)
                        .eq(ExamUser::getUserId, userId));
        if (examUser == null) {
            throw new BusinessException(ErrorCode.EXAM_NO_PERMISSION);
        }

        ExamRecord existingRecord = examRecordMapper.selectOne(
                new LambdaQueryWrapper<ExamRecord>()
                        .eq(ExamRecord::getExamId, examId)
                        .eq(ExamRecord::getUserId, userId));
        if (existingRecord != null) {
            if (existingRecord.getStatus() == 1 || existingRecord.getStatus() == 2) {
                throw new BusinessException(ErrorCode.EXAM_ALREADY_SUBMITTED);
            }
            return existingRecord;
        }

        Paper paper = paperMapper.selectById(exam.getPaperId());

        ExamRecord record = new ExamRecord();
        record.setExamId(examId);
        record.setUserId(userId);
        record.setPaperId(exam.getPaperId());
        record.setTotalScore(paper.getTotalScore());
        record.setScore(BigDecimal.ZERO);
        record.setCorrectCount(0);
        record.setWrongCount(0);
        record.setStatus(0);
        record.setStartTime(now);
        examRecordMapper.insert(record);

        List<PaperQuestion> paperQuestions = paperQuestionMapper.selectList(
                new LambdaQueryWrapper<PaperQuestion>()
                        .eq(PaperQuestion::getPaperId, exam.getPaperId())
                        .orderByAsc(PaperQuestion::getSort));

        List<Long> questionIds = paperQuestions.stream().map(PaperQuestion::getQuestionId).toList();
        List<Question> questions = questionMapper.selectBatchIds(questionIds);

        for (PaperQuestion pq : paperQuestions) {
            Question question = questions.stream()
                    .filter(q -> q.getId().equals(pq.getQuestionId()))
                    .findFirst().orElse(null);
            if (question != null) {
                Answer answer = new Answer();
                answer.setRecordId(record.getId());
                answer.setQuestionId(pq.getQuestionId());
                answer.setQuestionType(question.getType());
                answer.setCorrectAnswer(question.getAnswer());
                answer.setQuestionScore(pq.getScore());
                answer.setScore(BigDecimal.ZERO);
                answerMapper.insert(answer);
            }
        }

        return record;
    }

    @Override
    @Transactional
    public void saveAnswers(Long recordId, List<AnswerItem> answers) {
        ExamRecord record = examRecordMapper.selectById(recordId);
        if (record == null || record.getStatus() != 0) {
            throw new BusinessException(ErrorCode.EXAM_ALREADY_SUBMITTED);
        }

        for (AnswerItem item : answers) {
            Answer answer = answerMapper.selectOne(
                    new LambdaQueryWrapper<Answer>()
                            .eq(Answer::getRecordId, recordId)
                            .eq(Answer::getQuestionId, item.getQuestionId()));
            if (answer != null) {
                answer.setUserAnswer(item.getAnswer());
                answerMapper.updateById(answer);
            }
        }
    }

    @Override
    @Transactional
    public ExamRecord submitExam(Long recordId) {
        ExamRecord record = examRecordMapper.selectById(recordId);
        if (record == null || record.getStatus() != 0) {
            throw new BusinessException(ErrorCode.EXAM_ALREADY_SUBMITTED);
        }

        List<Answer> answers = answerMapper.selectList(
                new LambdaQueryWrapper<Answer>().eq(Answer::getRecordId, recordId));

        BigDecimal totalScore = BigDecimal.ZERO;
        int correctCount = 0;
        int wrongCount = 0;
        boolean hasShortAnswer = false;

        for (Answer answer : answers) {
            Question question = questionMapper.selectById(answer.getQuestionId());
            if (question == null) continue;

            boolean isCorrect = false;
            switch (question.getType()) {
                case 1:
                case 3:
                    if (answer.getUserAnswer() != null) {
                        isCorrect = answer.getUserAnswer().equals(question.getAnswer());
                    }
                    break;
                case 2:
                    if (answer.getUserAnswer() != null && question.getAnswer() != null) {
                        Set<String> userSet = new HashSet<>(List.of(answer.getUserAnswer().split(",")));
                        Set<String> correctSet = new HashSet<>(List.of(question.getAnswer().split(",")));
                        isCorrect = userSet.equals(correctSet);
                    }
                    break;
                case 4:
                    hasShortAnswer = true;
                    continue;
            }

            answer.setIsCorrect(isCorrect ? 1 : 0);
            answer.setScore(isCorrect ? answer.getQuestionScore() : BigDecimal.ZERO);
            answerMapper.updateById(answer);

            if (isCorrect) {
                correctCount++;
                totalScore = totalScore.add(answer.getQuestionScore());
            } else {
                wrongCount++;
            }
        }

        record.setScore(totalScore);
        record.setCorrectCount(correctCount);
        record.setWrongCount(wrongCount);
        record.setStatus(hasShortAnswer ? 2 : 1);
        record.setSubmitTime(LocalDateTime.now());
        examRecordMapper.updateById(record);

        updateExamStatistics(record.getExamId());

        return record;
    }

    private void updateExamStatistics(Long examId) {
        List<ExamRecord> records = examRecordMapper.selectList(
                new LambdaQueryWrapper<ExamRecord>()
                        .eq(ExamRecord::getExamId, examId)
                        .in(ExamRecord::getStatus, 1, 2));

        Exam exam = baseMapper.selectById(examId);
        int totalUser = examUserMapper.selectCount(
                new LambdaQueryWrapper<ExamUser>().eq(ExamUser::getExamId, examId)).intValue();
        int submitUser = records.size();

        BigDecimal maxScore = records.stream().map(ExamRecord::getScore).max(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
        BigDecimal minScore = records.stream().map(ExamRecord::getScore).min(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
        BigDecimal avgScore = totalScoreSum(records).divide(BigDecimal.valueOf(submitUser), 2, RoundingMode.HALF_UP);

        Paper paper = paperMapper.selectById(exam.getPaperId());
        BigDecimal passScore = paper.getPassScore();
        int passCount = records.stream().filter(r -> r.getScore().compareTo(passScore) >= 0).toList().size();
        BigDecimal passRate = BigDecimal.valueOf(passCount).multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(submitUser), 2, RoundingMode.HALF_UP);

        Statistics statistics = statisticsMapper.selectOne(
                new LambdaQueryWrapper<Statistics>().eq(Statistics::getExamId, examId));

        if (statistics == null) {
            statistics = new Statistics();
            statistics.setExamId(examId);
        }

        statistics.setTotalUser(totalUser);
        statistics.setSubmitUser(submitUser);
        statistics.setMaxScore(maxScore);
        statistics.setMinScore(minScore);
        statistics.setAvgScore(avgScore);
        statistics.setPassCount(passCount);
        statistics.setPassRate(passRate);

        if (statistics.getId() == null) {
            statisticsMapper.insert(statistics);
        } else {
            statisticsMapper.updateById(statistics);
        }
    }

    private BigDecimal totalScoreSum(List<ExamRecord> records) {
        return records.stream().map(ExamRecord::getScore).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}