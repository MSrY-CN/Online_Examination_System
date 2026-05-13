package com.exam.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.exam.system.entity.QCategory;
import java.util.List;

public interface ICategoryService extends IService<QCategory> {
    List<QCategory> getCategoryTree();
    void createCategory(QCategory category);
    void updateCategory(QCategory category);
    void deleteCategory(Long id);
}