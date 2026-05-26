package com.exam.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.exam.common.common.PageResult;
import com.exam.common.common.PageRequest;
import com.exam.system.entity.Paper;
import com.exam.system.entity.PaperQuestion;
import java.util.List;

public interface IPaperService extends IService<Paper> {
    PageResult<Paper> listPapers(PageRequest pageRequest, String name, Integer status);
    Paper getPaperDetail(Long id);
    List<PaperQuestion> getPaperQuestions(Long paperId);
    void createPaper(Paper paper, List<PaperQuestion> questions);
    Paper autoGeneratePaper(Paper paper, List<GenerateRule> rules);
    void updatePaper(Paper paper, List<PaperQuestion> questions);
    void deletePaper(Long id);
    void publishPaper(Long id);
}
