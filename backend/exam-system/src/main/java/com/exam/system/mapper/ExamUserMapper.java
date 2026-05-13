package com.exam.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.exam.system.entity.ExamUser;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ExamUserMapper extends BaseMapper<ExamUser> {
}