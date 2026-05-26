package com.exam.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.exam.common.common.PageResult;
import com.exam.common.common.PageRequest;
import com.exam.common.exception.BusinessException;
import com.exam.common.exception.ErrorCode;
import com.exam.system.entity.Paper;
import com.exam.system.entity.PaperQuestion;
import com.exam.system.entity.Question;
import com.exam.system.mapper.PaperMapper;
import com.exam.system.mapper.PaperQuestionMapper;
import com.exam.system.mapper.QuestionMapper;
import com.exam.system.service.GenerateRule;
import com.exam.system.service.IPaperService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaperServiceImpl extends ServiceImpl<PaperMapper, Paper> implements IPaperService {

    private final PaperQuestionMapper paperQuestionMapper;
    private final QuestionMapper questionMapper;

    @Override
    public PageResult<Paper> listPapers(PageRequest pageRequest, String name, Integer status) {
        Page<Paper> page = new Page<>(pageRequest.getPageNum(), pageRequest.getPageSize());
        LambdaQueryWrapper<Paper> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(name != null, Paper::getName, name);
        wrapper.eq(status != null, Paper::getStatus, status);
        wrapper.orderByDesc(Paper::getCreateTime);
        page = baseMapper.selectPage(page, wrapper);
        return new PageResult<>(page.getRecords(), page.getTotal(), pageRequest.getPageNum(), pageRequest.getPageSize());
    }

    @Override
    public Paper getPaperDetail(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    public List<PaperQuestion> getPaperQuestions(Long paperId) {
        return paperQuestionMapper.selectList(
                new LambdaQueryWrapper<PaperQuestion>().eq(PaperQuestion::getPaperId, paperId).orderByAsc(PaperQuestion::getSort));
    }

    @Override
    @Transactional
    public void createPaper(Paper paper, List<PaperQuestion> questions) {
        BigDecimal totalScore = questions.stream()
                .map(PaperQuestion::getScore)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        paper.setTotalScore(totalScore);
        paper.setStatus(0);
        baseMapper.insert(paper);

        for (int i = 0; i < questions.size(); i++) {
            PaperQuestion pq = questions.get(i);
            pq.setPaperId(paper.getId());
            pq.setSort(i + 1);
            paperQuestionMapper.insert(pq);
        }
    }

    @Override
    @Transactional
    public Paper autoGeneratePaper(Paper paper, List<GenerateRule> rules) {
        List<PaperQuestion> questions = new ArrayList<>();
        BigDecimal totalScore = BigDecimal.ZERO;

        for (GenerateRule rule : rules) {
            List<Question> randomQuestions = questionMapper.randomSelectByRule(
                    rule.getType(), rule.getDifficulty(), rule.getCategoryId(), rule.getCount());
            if (randomQuestions.size() < rule.getCount()) {
                throw new BusinessException(ErrorCode.QUESTION_NOT_ENOUGH);
            }
            for (Question q : randomQuestions) {
                PaperQuestion pq = new PaperQuestion();
                pq.setQuestionId(q.getId());
                pq.setScore(rule.getScore());
                questions.add(pq);
                totalScore = totalScore.add(rule.getScore());
            }
        }

        paper.setTotalScore(totalScore);
        paper.setStatus(0);
        baseMapper.insert(paper);

        for (int i = 0; i < questions.size(); i++) {
            PaperQuestion pq = questions.get(i);
            pq.setPaperId(paper.getId());
            pq.setSort(i + 1);
            paperQuestionMapper.insert(pq);
        }
        return paper;
    }

    @Override
    @Transactional
    public void updatePaper(Paper paper, List<PaperQuestion> questions) {
        Paper existing = baseMapper.selectById(paper.getId());
        if (existing == null) {
            throw new BusinessException(ErrorCode.PAPER_NOT_FOUND);
        }
        if (existing.getStatus() == 1) {
            throw new BusinessException(ErrorCode.PAPER_ALREADY_PUBLISHED);
        }

        BigDecimal totalScore = questions.stream()
                .map(PaperQuestion::getScore)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        paper.setTotalScore(totalScore);
        baseMapper.updateById(paper);

        paperQuestionMapper.delete(new LambdaQueryWrapper<PaperQuestion>().eq(PaperQuestion::getPaperId, paper.getId()));
        for (int i = 0; i < questions.size(); i++) {
            PaperQuestion pq = questions.get(i);
            pq.setPaperId(paper.getId());
            pq.setSort(i + 1);
            paperQuestionMapper.insert(pq);
        }
    }

    @Override
    public void deletePaper(Long id) {
        baseMapper.deleteById(id);
        paperQuestionMapper.delete(new LambdaQueryWrapper<PaperQuestion>().eq(PaperQuestion::getPaperId, id));
    }

    @Override
    public void publishPaper(Long id) {
        Paper paper = new Paper();
        paper.setId(id);
        paper.setStatus(1);
        baseMapper.updateById(paper);
    }
}
