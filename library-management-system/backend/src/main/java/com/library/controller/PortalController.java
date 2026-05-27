package com.library.controller;

import com.library.dto.ApiResponse;
import com.library.entity.Book;
import com.library.entity.BookCategory;
import com.library.service.BookCategoryService;
import com.library.service.BookService;
import com.library.service.BorrowService;
import com.library.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 门户首页控制器
 */
@Slf4j
@Tag(name = "门户首页", description = "学生门户首页相关API")
@RestController
@RequestMapping("/portal")
public class PortalController {

    @Autowired
    private BookService bookService;

    @Autowired
    private BookCategoryService bookCategoryService;

    @Autowired
    private BorrowService borrowService;

    @Autowired
    private UserService userService;

    @Operation(summary = "获取门户首页统计数据")
    @GetMapping("/statistics")
    public ApiResponse<Map<String, Object>> getPortalStatistics() {
        log.info("获取门户首页统计数据");
        
        try {
            Map<String, Object> statistics = new HashMap<>();
            
            // 馆藏图书总数
            long totalBooks = bookService.count();
            statistics.put("totalBooks", totalBooks);
            
            // 在线用户数（活跃用户）
            long activeUsers = userService.count();
            statistics.put("activeUsers", activeUsers);
            
            // 今日借阅数
            long todayBorrows = borrowService.getTodayBorrowCount();
            statistics.put("todayBorrows", todayBorrows);
            
            // 开放时间
            statistics.put("openingHours", "8:00-22:00");
            
            log.info("统计数据: {}", statistics);
            return ApiResponse.success(statistics);
        } catch (Exception e) {
            log.error("获取统计数据失败", e);
            return ApiResponse.error("获取统计数据失败: " + e.getMessage());
        }
    }
    
    @Operation(summary = "测试接口")
    @GetMapping("/test")
    public ApiResponse<String> test() {
        return ApiResponse.success("Portal API 工作正常！");
    }

    @Operation(summary = "获取图书分类及数量")
    @GetMapping("/categories")
    public ApiResponse<List<CategoryWithCount>> getCategoriesWithCount() {
        log.info("获取图书分类及数量");
        
        try {
            List<BookCategory> categories = bookCategoryService.list();
            log.info("查询到分类数量: {}", categories.size());
            
            List<CategoryWithCount> result = categories.stream()
                    .map(category -> {
                        CategoryWithCount dto = new CategoryWithCount();
                        dto.setId(category.getId());
                        dto.setName(category.getName());
                        dto.setCode(category.getCode());
                        // 获取该分类下的图书数量
                        long count = bookService.countByCategory(category.getId());
                        dto.setCount(count);
                        log.info("分类 {} ({}) 的图书数量: {}", category.getName(), category.getId(), count);
                        return dto;
                    })
                    .collect(Collectors.toList());
            
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("获取分类数据失败", e);
            return ApiResponse.error("获取分类数据失败: " + e.getMessage());
        }
    }

    @Operation(summary = "获取热门图书")
    @GetMapping("/popular-books")
    public ApiResponse<List<Book>> getPopularBooks(
            @RequestParam(defaultValue = "8") Integer limit) {
        log.info("获取热门图书，限制: {}", limit);
        
        try {
            List<Book> popularBooks = bookService.getPopularBooks(limit);
            log.info("成功获取热门图书，数量: {}", popularBooks.size());
            return ApiResponse.success(popularBooks);
        } catch (Exception e) {
            log.error("获取热门图书失败", e);
            return ApiResponse.error("获取热门图书失败: " + e.getMessage());
        }
    }

    @Operation(summary = "获取最新图书")
    @GetMapping("/new-books")
    public ApiResponse<List<Book>> getNewBooks(
            @RequestParam(defaultValue = "8") Integer limit) {
        log.info("获取最新图书，限制: {}", limit);
        
        try {
            List<Book> newBooks = bookService.getNewBooks(limit);
            log.info("成功获取最新图书，数量: {}", newBooks.size());
            return ApiResponse.success(newBooks);
        } catch (Exception e) {
            log.error("获取最新图书失败", e);
            return ApiResponse.error("获取最新图书失败: " + e.getMessage());
        }
    }

    @Operation(summary = "获取推荐图书")
    @GetMapping("/recommended-books")
    public ApiResponse<List<Book>> getRecommendedBooks(
            @RequestParam(defaultValue = "8") Integer limit) {
        log.info("获取推荐图书，限制: {}", limit);
        
        try {
            // 可以根据用户借阅历史推荐，这里先返回热门图书
            List<Book> recommendedBooks = bookService.getPopularBooks(limit);
            log.info("成功获取推荐图书，数量: {}", recommendedBooks.size());
            return ApiResponse.success(recommendedBooks);
        } catch (Exception e) {
            log.error("获取推荐图书失败", e);
            return ApiResponse.error("获取推荐图书失败: " + e.getMessage());
        }
    }

    @Operation(summary = "根据分类获取图书")
    @GetMapping("/books-by-category")
    public ApiResponse<List<Book>> getBooksByCategory(
            @RequestParam Long categoryId,
            @RequestParam(defaultValue = "new") String sortType,
            @RequestParam(defaultValue = "12") Integer limit) {
        log.info("根据分类获取图书，分类ID: {}, 排序类型: {}, 限制: {}", categoryId, sortType, limit);
        
        try {
            List<Book> books = bookService.getBooksByCategory(categoryId, sortType, limit);
            log.info("成功获取分类图书，数量: {}", books.size());
            return ApiResponse.success(books);
        } catch (Exception e) {
            log.error("获取分类图书失败", e);
            return ApiResponse.error("获取分类图书失败: " + e.getMessage());
        }
    }

    @Operation(summary = "搜索图书")
    @GetMapping("/search")
    public ApiResponse<List<Book>> searchBooks(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "12") Integer size) {
        log.info("搜索图书，关键词: {}, 页码: {}, 每页数量: {}", keyword, page, size);
        
        try {
            List<Book> books = bookService.fullTextSearch(keyword, size);
            log.info("成功搜索图书，数量: {}", books.size());
            return ApiResponse.success(books);
        } catch (Exception e) {
            log.error("搜索图书失败", e);
            return ApiResponse.error("搜索图书失败: " + e.getMessage());
        }
    }

    /**
     * 分类及数量DTO
     */
    @Data
    public static class CategoryWithCount {
        private Long id;
        private String name;
        private String code;
        private Long count;
    }
}
