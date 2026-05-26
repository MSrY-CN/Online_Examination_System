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
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ExamServiceImpl extends ServiceImpl<ExamMapper, Exam> implements IExamService {

    private static final int START_TIME_TOLERANCE_SECONDS = 3;

    private final ExamUserMapper examUserMapper;
    private final ExamRecordMapper examRecordMapper;
    private final AnswerMapper answerMapper;
    private final PaperMapper paperMapper;
    private final PaperQuestionMapper paperQuestionMapper;
    private final QuestionMapper questionMapper;
    private final StatisticsMapper statisticsMapper;

    @Override
    public PageResult<Exam> listExams(PageRequest pageRequest, String name, Integer status) {
        LambdaQueryWrapper<Exam> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(name != null, Exam::getName, name);
        wrapper.orderByDesc(Exam::getCreateTime);
        List<Exam> exams = baseMapper.selectList(wrapper).stream()
                .map(this::applyDynamicStatus)
                .filter(exam -> status == null || status.equals(exam.getStatus()))
                .toList();
        return pageList(exams, pageRequest);
    }

    @Override
    public PageResult<Exam> listMyExams(Long userId, PageRequest pageRequest) {
        List<ExamUser> examUsers = examUserMapper.selectList(
                new LambdaQueryWrapper<ExamUser>().eq(ExamUser::getUserId, userId));
        if (examUsers.isEmpty()) {
            return new PageResult<>(List.of(), 0, pageRequest.getPageNum(), pageRequest.getPageSize());
        }
        List<Long> examIds = examUsers.stream().map(ExamUser::getExamId).toList();

        LambdaQueryWrapper<Exam> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Exam::getId, examIds);
        wrapper.orderByDesc(Exam::getStartTime);
        List<Exam> exams = baseMapper.selectList(wrapper).stream()
                .map(this::applyDynamicStatus)
                .toList();
        return pageList(exams, pageRequest);
    }

    @Override
    public PageResult<ExamRecord> listMyExamRecords(Long userId, PageRequest pageRequest, Integer status) {
        List<ExamUser> examUsers = examUserMapper.selectList(
                new LambdaQueryWrapper<ExamUser>().eq(ExamUser::getUserId, userId));
        if (examUsers.isEmpty()) {
            return new PageResult<>(List.of(), 0, pageRequest.getPageNum(), pageRequest.getPageSize());
        }
        List<Long> examIds = examUsers.stream().map(ExamUser::getExamId).toList();

        LambdaQueryWrapper<Exam> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Exam::getId, examIds);
        wrapper.orderByDesc(Exam::getStartTime);
        List<Exam> exams = baseMapper.selectList(wrapper).stream()
                .map(this::applyDynamicStatus)
                .filter(exam -> status == null || status.equals(exam.getStatus()))
                .toList();

        PageResult<Exam> page = pageList(exams, pageRequest);

        List<ExamRecord> records = page.getList().stream().map(exam -> {
            ExamRecord record = examRecordMapper.selectOne(new LambdaQueryWrapper<ExamRecord>()
                    .eq(ExamRecord::getExamId, exam.getId())
                    .eq(ExamRecord::getUserId, userId));
            if (record == null) {
                record = new ExamRecord();
                record.setExamId(exam.getId());
                record.setUserId(userId);
                record.setPaperId(exam.getPaperId());
                record.setStatus(0);
            }
            return record;
        }).toList();

        return new PageResult<>(records, page.getTotal(), page.getPageNum(), page.getPageSize());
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
        return applyDynamicStatus(baseMapper.selectById(id));
    }

    @Override
    public boolean isExamAssigned(Long examId, Long userId) {
        return examUserMapper.selectCount(new LambdaQueryWrapper<ExamUser>()
                .eq(ExamUser::getExamId, examId)
                .eq(ExamUser::getUserId, userId)) > 0;
    }

    @Override
    @Transactional
    public ExamRecord startExam(Long examId, Long userId) {
        Exam exam = baseMapper.selectById(examId);
        if (exam == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }

        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(exam.getStartTime().minusSeconds(START_TIME_TOLERANCE_SECONDS))) {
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
    public void saveAnswers(Long recordId, Long userId, List<AnswerItem> answers) {
        ExamRecord record = getOwnedAnsweringRecord(recordId, userId);
        if (record.getStatus() != 0) {
            throw new BusinessException(ErrorCode.EXAM_ALREADY_SUBMITTED);
        }
        saveAnswerItems(recordId, answers);
    }

    private void saveAnswerItems(Long recordId, List<AnswerItem> answers) {
        if (answers == null || answers.isEmpty()) {
            return;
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
    public ExamRecord submitExam(Long recordId, Long userId, List<AnswerItem> answers) {
        ExamRecord record = getOwnedAnsweringRecord(recordId, userId);
        if (record.getStatus() != 0) {
            throw new BusinessException(ErrorCode.EXAM_ALREADY_SUBMITTED);
        }
        saveAnswerItems(recordId, answers);

        List<Answer> savedAnswers = answerMapper.selectList(
                new LambdaQueryWrapper<Answer>().eq(Answer::getRecordId, recordId));

        BigDecimal totalScore = BigDecimal.ZERO;
        int correctCount = 0;
        int wrongCount = 0;

        for (Answer answer : savedAnswers) {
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
                        Set<String> userSet = parseChoiceAnswer(answer.getUserAnswer());
                        Set<String> correctSet = parseChoiceAnswer(question.getAnswer());
                        isCorrect = userSet.equals(correctSet);
                    }
                    break;
                case 4:
                    answer.setIsCorrect(null);
                    answer.setScore(BigDecimal.ZERO);
                    answerMapper.updateById(answer);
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
        record.setStatus(1);
        record.setSubmitTime(LocalDateTime.now());
        examRecordMapper.updateById(record);

        updateExamStatistics(record.getExamId());

        return record;
    }

    @Override
    @Transactional
    public ExamRecord gradeShortAnswers(Long recordId, List<GradeItem> items) {
        ExamRecord record = examRecordMapper.selectById(recordId);
        if (record == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        if (items == null || items.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR);
        }

        for (GradeItem item : items) {
            Answer answer = answerMapper.selectOne(new LambdaQueryWrapper<Answer>()
                    .eq(Answer::getRecordId, recordId)
                    .eq(Answer::getQuestionId, item.getQuestionId()));
            if (answer == null) {
                throw new BusinessException(ErrorCode.NOT_FOUND);
            }
            if (answer.getQuestionType() == null || answer.getQuestionType() != 4) {
                throw new BusinessException(ErrorCode.PARAM_ERROR);
            }
            if (item.getScore().compareTo(BigDecimal.ZERO) < 0
                    || item.getScore().compareTo(answer.getQuestionScore()) > 0) {
                throw new BusinessException(ErrorCode.PARAM_ERROR);
            }
            answer.setScore(item.getScore());
            answer.setIsCorrect(item.getScore().compareTo(BigDecimal.ZERO) > 0 ? 1 : 0);
            answerMapper.updateById(answer);
        }

        recalculateRecord(record, 2);
        updateExamStatistics(record.getExamId());
        return examRecordMapper.selectById(recordId);
    }

    private ExamRecord getOwnedAnsweringRecord(Long recordId, Long userId) {
        ExamRecord record = examRecordMapper.selectById(recordId);
        if (record == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        if (!record.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        return record;
    }

    private Set<String> parseChoiceAnswer(String rawAnswer) {
        Set<String> values = new HashSet<>();
        if (rawAnswer == null) {
            return values;
        }
        String normalized = rawAnswer.replaceAll("\\s+", "");
        if (normalized.contains(",")) {
            for (String item : normalized.split(",")) {
                if (!item.isBlank()) {
                    values.add(item);
                }
            }
            return values;
        }
        for (int i = 0; i < normalized.length(); i++) {
            values.add(String.valueOf(normalized.charAt(i)));
        }
        return values;
    }

    private void recalculateRecord(ExamRecord record, Integer status) {
        List<Answer> answers = answerMapper.selectList(
                new LambdaQueryWrapper<Answer>().eq(Answer::getRecordId, record.getId()));
        BigDecimal totalScore = BigDecimal.ZERO;
        int correctCount = 0;
        int wrongCount = 0;
        for (Answer answer : answers) {
            if (answer.getScore() != null) {
                totalScore = totalScore.add(answer.getScore());
            }
            if (answer.getIsCorrect() != null && answer.getIsCorrect() == 1) {
                correctCount++;
            } else {
                wrongCount++;
            }
        }
        record.setScore(totalScore);
        record.setCorrectCount(correctCount);
        record.setWrongCount(wrongCount);
        record.setStatus(status);
        examRecordMapper.updateById(record);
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
        BigDecimal avgScore = submitUser == 0 ? BigDecimal.ZERO :
                totalScoreSum(records).divide(BigDecimal.valueOf(submitUser), 2, RoundingMode.HALF_UP);

        Paper paper = paperMapper.selectById(exam.getPaperId());
        BigDecimal passScore = paper.getPassScore();
        int passCount = records.stream().filter(r -> r.getScore().compareTo(passScore) >= 0).toList().size();
        BigDecimal passRate = submitUser == 0 ? BigDecimal.ZERO :
                BigDecimal.valueOf(passCount).multiply(BigDecimal.valueOf(100))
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

    private Exam applyDynamicStatus(Exam exam) {
        if (exam == null) {
            return null;
        }
        exam.setStatus(calculateDynamicStatus(exam));
        return exam;
    }

    private Integer calculateDynamicStatus(Exam exam) {
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(exam.getStartTime())) {
            return 0;
        }
        if (now.isAfter(exam.getEndTime())) {
            return 2;
        }
        return 1;
    }

    private <T> PageResult<T> pageList(List<T> list, PageRequest pageRequest) {
        int total = list.size();
        int pageNum = pageRequest.getPageNum();
        int pageSize = pageRequest.getPageSize();
        int fromIndex = Math.max((pageNum - 1) * pageSize, 0);
        if (fromIndex >= total) {
            return new PageResult<>(List.of(), total, pageNum, pageSize);
        }
        int toIndex = Math.min(fromIndex + pageSize, total);
        return new PageResult<>(new ArrayList<>(list.subList(fromIndex, toIndex)), total, pageNum, pageSize);
    }
}
