package com.library.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.library.dto.CategoryDto;
import com.library.entity.BookCategory;
import com.library.mapper.BookCategoryMapper;
import com.library.service.BookCategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Map;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 图书分类服务实现类
 * 
 * @author Library Management System
 * @since 2025-01-18
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BookCategoryServiceImpl extends ServiceImpl<BookCategoryMapper, BookCategory> implements BookCategoryService {

    private final BookCategoryMapper categoryMapper;

    @Override
    public List<CategoryDto> getCategoryTree() {
        List<BookCategory> allCategories = categoryMapper.selectTreeList();
        return buildCategoryTree(allCategories, 0L);
    }

    @Override
    public List<CategoryDto> getTopLevelCategories() {
        List<BookCategory> topCategories = categoryMapper.selectTopLevel();
        return topCategories.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<CategoryDto> getChildrenByParentId(Long parentId) {
        List<BookCategory> children = categoryMapper.selectByParentId(parentId);
        return children.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BookCategory createCategory(CategoryDto categoryDto) {
        // 验证数据
        validateCategoryData(categoryDto);

        // 检查编码是否存在
        if (isCodeExists(categoryDto.getCode())) {
            throw new RuntimeException("分类编码已存在");
        }

        // 检查名称是否存在
        if (isNameExists(categoryDto.getName())) {
            throw new RuntimeException("分类名称已存在");
        }

        // 验证层级
        if (!isValidLevel(categoryDto.getParentId(), categoryDto.getLevel())) {
            throw new RuntimeException("分类层级不正确");
        }

        BookCategory category = new BookCategory();
        BeanUtils.copyProperties(categoryDto, category);
        category.setCreatedTime(LocalDateTime.now());
        category.setUpdatedTime(LocalDateTime.now());

        if (save(category)) {
            log.info("创建图书分类成功: {}", category.getName());
            return category;
        } else {
            throw new RuntimeException("创建图书分类失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BookCategory updateCategory(Long id, CategoryDto categoryDto) {
        BookCategory existingCategory = getById(id);
        if (existingCategory == null) {
            throw new RuntimeException("分类不存在");
        }

        // 检查编码是否被其他分类使用
        BookCategory codeCategory = getCategoryByCode(categoryDto.getCode());
        if (codeCategory != null && !codeCategory.getId().equals(id)) {
            throw new RuntimeException("分类编码已被其他分类使用");
        }

        // 检查名称是否被其他分类使用
        BookCategory nameCategory = getCategoryByName(categoryDto.getName());
        if (nameCategory != null && !nameCategory.getId().equals(id)) {
            throw new RuntimeException("分类名称已被其他分类使用");
        }

        // 更新字段
        existingCategory.setName(categoryDto.getName());
        existingCategory.setCode(categoryDto.getCode());
        existingCategory.setDescription(categoryDto.getDescription());
        existingCategory.setSort(categoryDto.getSort());
        existingCategory.setUpdatedTime(LocalDateTime.now());

        if (updateById(existingCategory)) {
            log.info("更新图书分类成功: {}", existingCategory.getName());
            return existingCategory;
        } else {
            throw new RuntimeException("更新图书分类失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteCategory(Long id) {
        if (!canDelete(id)) {
            throw new RuntimeException("该分类下存在图书或子分类，无法删除");
        }

        BookCategory category = getById(id);
        if (category == null) {
            throw new RuntimeException("分类不存在");
        }

        if (removeById(id)) {
            log.info("删除图书分类成功: {}", category.getName());
            return true;
        }
        return false;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchDeleteCategories(List<Long> ids) {
        // 检查所有分类是否可以删除
        for (Long id : ids) {
            if (!canDelete(id)) {
                throw new RuntimeException("存在分类下有图书或子分类，无法批量删除");
            }
        }

        if (removeByIds(ids)) {
            log.info("批量删除图书分类成功: {}", ids);
            return true;
        }
        return false;
    }

    @Override
    public boolean isCodeExists(String code) {
        return getCategoryByCode(code) != null;
    }

    @Override
    public boolean isNameExists(String name) {
        return getCategoryByName(name) != null;
    }

    @Override
    public boolean canDelete(Long id) {
        // 检查是否有子分类
        int childrenCount = categoryMapper.countChildren(id);
        if (childrenCount > 0) {
            return false;
        }

        // 检查是否有图书
        int bookCount = categoryMapper.countBooks(id);
        return bookCount == 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean moveCategory(Long id, Long newParentId) {
        BookCategory category = getById(id);
        if (category == null) {
            throw new RuntimeException("分类不存在");
        }

        // 不能移动到自己或自己的子分类下
        if (id.equals(newParentId)) {
            throw new RuntimeException("不能移动到自己下面");
        }

        List<Long> childrenIds = getAllChildrenIds(id);
        if (childrenIds.contains(newParentId)) {
            throw new RuntimeException("不能移动到自己的子分类下面");
        }

        // 计算新的层级
        Integer newLevel = 1;
        if (!newParentId.equals(0L)) {
            BookCategory parentCategory = getById(newParentId);
            if (parentCategory == null) {
                throw new RuntimeException("父分类不存在");
            }
            newLevel = parentCategory.getLevel() + 1;
        }

        // 更新分类
        int result = categoryMapper.updateLevelAndParent(id, newLevel, newParentId);
        
        if (result > 0) {
            log.info("移动图书分类成功: {} -> {}", id, newParentId);
            return true;
        }
        return false;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateSort(List<CategoryDto> categories) {
        List<BookCategory> updateList = new ArrayList<>();
        
        for (CategoryDto dto : categories) {
            BookCategory category = new BookCategory();
            category.setId(dto.getId());
            category.setSort(dto.getSort());
            updateList.add(category);
        }

        try {
            categoryMapper.batchUpdateSort(updateList);
            log.info("批量更新分类排序成功");
            return true;
        } catch (Exception e) {
            log.error("批量更新分类排序失败: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public List<Map<String, Object>> getCategoryStatistics() {
        return categoryMapper.getCategoryStatistics();
    }

    @Override
    public BookCategory getCategoryByCode(String code) {
        return categoryMapper.findByCode(code);
    }

    @Override
    public BookCategory getCategoryByName(String name) {
        return categoryMapper.findByName(name);
    }

    @Override
    public String getCategoryPath(Long id) {
        BookCategory category = getById(id);
        if (category == null) {
            return "";
        }

        StringBuilder path = new StringBuilder();
        path.append(category.getCode()).append(" - ").append(category.getName());

        // 递归构建父级路径
        if (!category.getParentId().equals(0L)) {
            String parentPath = getCategoryPath(category.getParentId());
            if (!parentPath.isEmpty()) {
                path.insert(0, parentPath + " > ");
            }
        }

        return path.toString();
    }

    @Override
    public boolean isValidLevel(Long parentId, Integer level) {
        if (parentId == null || parentId.equals(0L)) {
            return level.equals(1);
        }

        BookCategory parent = getById(parentId);
        if (parent == null) {
            return false;
        }

        return level.equals(parent.getLevel() + 1);
    }

    @Override
    public List<Long> getAllChildrenIds(Long categoryId) {
        return categoryMapper.selectAllChildrenIds(categoryId);
    }

    /**
     * 构建分类树
     */
    private List<CategoryDto> buildCategoryTree(List<BookCategory> categories, Long parentId) {
        List<CategoryDto> result = new ArrayList<>();

        for (BookCategory category : categories) {
            if (category.getParentId().equals(parentId)) {
                CategoryDto dto = convertToDto(category);
                dto.setChildren(buildCategoryTree(categories, category.getId()));
                result.add(dto);
            }
        }

        return result;
    }

    /**
     * 转换为DTO
     */
    private CategoryDto convertToDto(BookCategory category) {
        CategoryDto dto = new CategoryDto();
        BeanUtils.copyProperties(category, dto);
        
        // 设置额外字段
        dto.setFullPath(getCategoryPath(category.getId()));
        dto.setCanDelete(canDelete(category.getId()));
        
        return dto;
    }

    /**
     * 验证分类数据
     */
    private void validateCategoryData(CategoryDto categoryDto) {
        if (categoryDto.getName() == null || categoryDto.getName().trim().isEmpty()) {
            throw new RuntimeException("分类名称不能为空");
        }
        if (categoryDto.getCode() == null || categoryDto.getCode().trim().isEmpty()) {
            throw new RuntimeException("分类编码不能为空");
        }
        if (categoryDto.getLevel() == null || categoryDto.getLevel() < 1 || categoryDto.getLevel() > 5) {
            throw new RuntimeException("分类层级必须在1-5之间");
        }
    }
}
