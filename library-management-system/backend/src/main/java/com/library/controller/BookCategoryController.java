package com.library.controller;

import com.library.dto.ApiResponse;
import com.library.dto.CategoryDto;
import com.library.entity.BookCategory;
import com.library.service.BookCategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * 图书分类管理控制器
 * 
 * @author Library Management System
 * @since 2025-01-18
 */
@Slf4j
@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
@Validated
public class BookCategoryController {

    private final BookCategoryService categoryService;

    /**
     * 获取分类树形结构
     */
    @GetMapping("/tree")
    public ApiResponse<List<CategoryDto>> getCategoryTree() {
        try {
            List<CategoryDto> result = categoryService.getCategoryTree();
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("获取分类树失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 获取顶级分类列表
     */
    @GetMapping("/top")
    public ApiResponse<List<CategoryDto>> getTopLevelCategories() {
        try {
            List<CategoryDto> result = categoryService.getTopLevelCategories();
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("获取顶级分类失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 根据父ID获取子分类
     */
    @GetMapping("/children/{parentId}")
    public ApiResponse<List<CategoryDto>> getChildrenByParentId(@PathVariable @NotNull Long parentId) {
        try {
            List<CategoryDto> result = categoryService.getChildrenByParentId(parentId);
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("获取子分类失败: parentId={}, error={}", parentId, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 根据ID查询分类详情
     */
    @GetMapping("/{id}")
    public ApiResponse<BookCategory> getCategoryById(@PathVariable @NotNull Long id) {
        try {
            BookCategory category = categoryService.getById(id);
            if (category == null) {
                return ApiResponse.notFound("分类不存在");
            }
            return ApiResponse.success(category);
        } catch (Exception e) {
            log.error("查询分类详情失败: categoryId={}, error={}", id, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 创建分类
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public ApiResponse<BookCategory> createCategory(@Valid @RequestBody CategoryDto categoryDto) {
        try {
            BookCategory category = categoryService.createCategory(categoryDto);
            log.info("创建图书分类成功: {}", category.getName());
            return ApiResponse.success(category, "创建分类成功");
        } catch (Exception e) {
            log.error("创建图书分类失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 更新分类
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public ApiResponse<BookCategory> updateCategory(@PathVariable @NotNull Long id, 
                                                   @Valid @RequestBody CategoryDto categoryDto) {
        try {
            BookCategory category = categoryService.updateCategory(id, categoryDto);
            log.info("更新图书分类成功: categoryId={}", id);
            return ApiResponse.success(category, "更新分类成功");
        } catch (Exception e) {
            log.error("更新图书分类失败: categoryId={}, error={}", id, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 删除分类
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public ApiResponse<Void> deleteCategory(@PathVariable @NotNull Long id) {
        try {
            boolean success = categoryService.deleteCategory(id);
            if (success) {
                log.info("删除图书分类成功: categoryId={}", id);
                return ApiResponse.success("删除分类成功");
            } else {
                return ApiResponse.error("删除分类失败");
            }
        } catch (Exception e) {
            log.error("删除图书分类失败: categoryId={}, error={}", id, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 批量删除分类
     */
    @DeleteMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public ApiResponse<Void> batchDeleteCategories(@RequestBody List<Long> categoryIds) {
        try {
            boolean success = categoryService.batchDeleteCategories(categoryIds);
            if (success) {
                log.info("批量删除图书分类成功: categoryIds={}", categoryIds);
                return ApiResponse.success("批量删除分类成功");
            } else {
                return ApiResponse.error("批量删除分类失败");
            }
        } catch (Exception e) {
            log.error("批量删除图书分类失败: categoryIds={}, error={}", categoryIds, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 移动分类
     */
    @PutMapping("/{id}/move")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public ApiResponse<Void> moveCategory(@PathVariable @NotNull Long id, 
                                         @RequestBody Map<String, Long> request) {
        try {
            Long newParentId = request.get("newParentId");
            if (newParentId == null) {
                return ApiResponse.paramError("新父分类ID不能为空");
            }
            
            boolean success = categoryService.moveCategory(id, newParentId);
            if (success) {
                log.info("移动图书分类成功: categoryId={}, newParentId={}", id, newParentId);
                return ApiResponse.success("移动分类成功");
            } else {
                return ApiResponse.error("移动分类失败");
            }
        } catch (Exception e) {
            log.error("移动图书分类失败: categoryId={}, error={}", id, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 更新分类排序
     */
    @PutMapping("/sort")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public ApiResponse<Void> updateSort(@RequestBody List<CategoryDto> categories) {
        try {
            boolean success = categoryService.updateSort(categories);
            if (success) {
                log.info("更新分类排序成功");
                return ApiResponse.success("更新排序成功");
            } else {
                return ApiResponse.error("更新排序失败");
            }
        } catch (Exception e) {
            log.error("更新分类排序失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 获取分类统计信息
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public ApiResponse<List<Map<String, Object>>> getCategoryStatistics() {
        try {
            List<Map<String, Object>> statistics = categoryService.getCategoryStatistics();
            return ApiResponse.success(statistics);
        } catch (Exception e) {
            log.error("获取分类统计信息失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 获取分类路径
     */
    @GetMapping("/{id}/path")
    public ApiResponse<String> getCategoryPath(@PathVariable @NotNull Long id) {
        try {
            String path = categoryService.getCategoryPath(id);
            return ApiResponse.success(path);
        } catch (Exception e) {
            log.error("获取分类路径失败: categoryId={}, error={}", id, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 检查分类编码是否存在
     */
    @GetMapping("/check-code")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public ApiResponse<Boolean> checkCode(@RequestParam String code) {
        try {
            boolean exists = categoryService.isCodeExists(code);
            return ApiResponse.success(!exists, exists ? "分类编码已存在" : "分类编码可用");
        } catch (Exception e) {
            log.error("检查分类编码失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 检查分类名称是否存在
     */
    @GetMapping("/check-name")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public ApiResponse<Boolean> checkName(@RequestParam String name) {
        try {
            boolean exists = categoryService.isNameExists(name);
            return ApiResponse.success(!exists, exists ? "分类名称已存在" : "分类名称可用");
        } catch (Exception e) {
            log.error("检查分类名称失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 检查分类是否可以删除
     */
    @GetMapping("/{id}/can-delete")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public ApiResponse<Boolean> canDelete(@PathVariable @NotNull Long id) {
        try {
            boolean canDelete = categoryService.canDelete(id);
            String message = canDelete ? "可以删除" : "该分类下存在图书或子分类，无法删除";
            return ApiResponse.success(canDelete, message);
        } catch (Exception e) {
            log.error("检查分类是否可删除失败: categoryId={}, error={}", id, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 获取所有子分类ID
     */
    @GetMapping("/{id}/children-ids")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public ApiResponse<List<Long>> getAllChildrenIds(@PathVariable @NotNull Long id) {
        try {
            List<Long> childrenIds = categoryService.getAllChildrenIds(id);
            return ApiResponse.success(childrenIds);
        } catch (Exception e) {
            log.error("获取子分类ID失败: categoryId={}, error={}", id, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }
}
