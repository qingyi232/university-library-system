package com.library.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.library.dto.CategoryDto;
import com.library.entity.BookCategory;

import java.util.List;
import java.util.Map;

/**
 * 图书分类服务接口
 * 
 * @author Library Management System
 * @since 2025-01-18
 */
public interface BookCategoryService extends IService<BookCategory> {

    /**
     * 获取分类树形结构
     */
    List<CategoryDto> getCategoryTree();

    /**
     * 获取顶级分类列表
     */
    List<CategoryDto> getTopLevelCategories();

    /**
     * 根据父ID获取子分类
     */
    List<CategoryDto> getChildrenByParentId(Long parentId);

    /**
     * 创建分类
     */
    BookCategory createCategory(CategoryDto categoryDto);

    /**
     * 更新分类
     */
    BookCategory updateCategory(Long id, CategoryDto categoryDto);

    /**
     * 删除分类
     */
    boolean deleteCategory(Long id);

    /**
     * 批量删除分类
     */
    boolean batchDeleteCategories(List<Long> ids);

    /**
     * 检查分类编码是否存在
     */
    boolean isCodeExists(String code);

    /**
     * 检查分类名称是否存在
     */
    boolean isNameExists(String name);

    /**
     * 检查分类是否可以删除
     */
    boolean canDelete(Long id);

    /**
     * 移动分类
     */
    boolean moveCategory(Long id, Long newParentId);

    /**
     * 更新分类排序
     */
    boolean updateSort(List<CategoryDto> categories);

    /**
     * 获取分类统计信息
     */
    List<Map<String, Object>> getCategoryStatistics();

    /**
     * 根据编码获取分类
     */
    BookCategory getCategoryByCode(String code);

    /**
     * 根据名称获取分类
     */
    BookCategory getCategoryByName(String name);

    /**
     * 获取分类的完整路径
     */
    String getCategoryPath(Long id);

    /**
     * 检查分类层级是否合法
     */
    boolean isValidLevel(Long parentId, Integer level);

    /**
     * 获取所有子分类ID
     */
    List<Long> getAllChildrenIds(Long categoryId);
}
