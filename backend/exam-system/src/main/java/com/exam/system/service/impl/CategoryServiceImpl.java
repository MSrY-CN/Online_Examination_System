package com.exam.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.exam.system.entity.QCategory;
import com.exam.system.mapper.CategoryMapper;
import com.exam.system.service.ICategoryService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, QCategory> implements ICategoryService {

    @Override
    public List<QCategory> getCategoryTree() {
        return lambdaQuery().orderByAsc(QCategory::getSort).list();
    }

    @Override
    public void createCategory(QCategory category) {
        baseMapper.insert(category);
    }

    @Override
    public void updateCategory(QCategory category) {
        baseMapper.updateById(category);
    }

    @Override
    public void deleteCategory(Long id) {
        baseMapper.deleteById(id);
    }
}