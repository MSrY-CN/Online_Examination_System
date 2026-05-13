package com.exam.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.exam.system.entity.Question;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface QuestionMapper extends BaseMapper<Question> {

    List<Question> randomSelectByRule(@Param("type") Integer type,
                                      @Param("difficulty") Integer difficulty,
                                      @Param("categoryId") Long categoryId,
                                      @Param("count") Integer count);
}