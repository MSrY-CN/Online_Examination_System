package com.exam.api.controller;

import com.exam.api.dto.CategoryDTO;
import com.exam.api.vo.CategoryTreeVO;
import com.exam.common.annotation.RequireRole;
import com.exam.common.common.Result;
import com.exam.system.entity.QCategory;
import com.exam.system.service.ICategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/category")
@Tag(name = "分类管理")
@RequiredArgsConstructor
public class CategoryController {

    private final ICategoryService categoryService;

    @GetMapping("/tree")
    @RequireRole("admin")
    @Operation(summary = "获取分类树")
    public Result<List<CategoryTreeVO>> getCategoryTree() {
        List<QCategory> categories = categoryService.getCategoryTree();
        List<CategoryTreeVO> voList = categories.stream().map(c -> {
            CategoryTreeVO vo = new CategoryTreeVO();
            vo.setId(c.getId());
            vo.setName(c.getName());
            vo.setParentId(c.getParentId());
            vo.setSort(c.getSort());
            return vo;
        }).toList();
        List<CategoryTreeVO> tree = buildTree(voList);
        return Result.success(tree);
    }

    private List<CategoryTreeVO> buildTree(List<CategoryTreeVO> all) {
        Map<Long, List<CategoryTreeVO>> parentMap = all.stream()
                .collect(Collectors.groupingBy(CategoryTreeVO::getParentId));
        List<CategoryTreeVO> roots = all.stream()
                .filter(c -> Objects.equals(c.getParentId(), 0L))
                .collect(Collectors.toList());
        for (CategoryTreeVO root : roots) {
            root.setChildren(getChildren(root.getId(), parentMap));
        }
        return roots;
    }

    private List<CategoryTreeVO> getChildren(Long parentId, Map<Long, List<CategoryTreeVO>> parentMap) {
        List<CategoryTreeVO> children = parentMap.getOrDefault(parentId, new ArrayList<>());
        for (CategoryTreeVO child : children) {
            child.setChildren(getChildren(child.getId(), parentMap));
        }
        return children;
    }

    @PostMapping
    @RequireRole("admin")
    @Operation(summary = "新增分类")
    public Result<Void> createCategory(@Valid @RequestBody CategoryDTO dto) {
        QCategory category = new QCategory();
        category.setName(dto.getName());
        category.setParentId(dto.getParentId() != null ? dto.getParentId() : 0);
        category.setSort(dto.getSort() != null ? dto.getSort() : 0);
        categoryService.createCategory(category);
        return Result.success();
    }

    @PutMapping("/{id}")
    @RequireRole("admin")
    @Operation(summary = "修改分类")
    public Result<Void> updateCategory(@PathVariable Long id, @Valid @RequestBody CategoryDTO dto) {
        QCategory category = new QCategory();
        category.setId(id);
        category.setName(dto.getName());
        category.setParentId(dto.getParentId());
        category.setSort(dto.getSort());
        categoryService.updateCategory(category);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @RequireRole("admin")
    @Operation(summary = "删除分类")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return Result.success();
    }
}
