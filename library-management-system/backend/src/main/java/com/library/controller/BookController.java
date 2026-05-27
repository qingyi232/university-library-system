package com.library.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.library.dto.ApiResponse;
import com.library.dto.BookDto;
import com.library.dto.BookSearchRequest;
import com.library.entity.Book;
import com.library.service.BookService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * 图书管理控制器
 * 
 * @author Library Management System
 * @since 2025-01-18
 */
@Slf4j
@RestController
@RequestMapping("/books")
@RequiredArgsConstructor
@Validated
public class BookController {

    private final BookService bookService;

    /**
     * 获取图书分类列表
     */
    @GetMapping("/categories")
    public ApiResponse<List<Map<String, Object>>> getBookCategories() {
        try {
            List<Map<String, Object>> categories = bookService.getBookCategories();
            return ApiResponse.success(categories);
        } catch (Exception e) {
            log.error("获取图书分类列表失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 分页查询图书列表
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN') or hasRole('TEACHER') or hasRole('STUDENT')")
    public ApiResponse<IPage<Book>> getBookPage(@ModelAttribute BookSearchRequest request) {
        try {
            IPage<Book> result = bookService.getBookPage(request);
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("查询图书列表失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 搜索图书
     */
    @PostMapping("/search")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN') or hasRole('TEACHER') or hasRole('STUDENT')")
    public ApiResponse<IPage<Book>> searchBooks(@Valid @RequestBody BookSearchRequest request) {
        try {
            IPage<Book> result = bookService.searchBooks(request);
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("搜索图书失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 全文搜索图书
     */
    @GetMapping("/fulltext-search")
    public ApiResponse<List<Book>> fullTextSearch(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "20") Integer limit) {
        try {
            List<Book> result = bookService.fullTextSearch(keyword, limit);
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("全文搜索图书失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 根据ID查询图书详情
     */
    @GetMapping("/{id}")
    public ApiResponse<Book> getBookById(@PathVariable @NotNull Long id) {
        try {
            Book book = bookService.getBookDetail(id);
            if (book == null) {
                return ApiResponse.notFound("图书不存在");
            }
            return ApiResponse.success(book);
        } catch (Exception e) {
            log.error("查询图书详情失败: bookId={}, error={}", id, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 创建图书
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public ApiResponse<Book> createBook(@Valid @RequestBody BookDto bookDto) {
        try {
            Book book = bookService.createBook(bookDto);
            log.info("创建图书成功: {}", book.getTitle());
            return ApiResponse.success(book, "创建图书成功");
        } catch (Exception e) {
            log.error("创建图书失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 更新图书
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public ApiResponse<Book> updateBook(@PathVariable @NotNull Long id, 
                                       @Valid @RequestBody BookDto bookDto) {
        try {
            Book book = bookService.updateBook(id, bookDto);
            log.info("更新图书成功: bookId={}", id);
            return ApiResponse.success(book, "更新图书成功");
        } catch (Exception e) {
            log.error("更新图书失败: bookId={}, error={}", id, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 删除图书
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public ApiResponse<Void> deleteBook(@PathVariable @NotNull Long id) {
        try {
            boolean success = bookService.deleteBook(id);
            if (success) {
                log.info("删除图书成功: bookId={}", id);
                return ApiResponse.success("删除图书成功");
            } else {
                return ApiResponse.error("删除图书失败");
            }
        } catch (Exception e) {
            log.error("删除图书失败: bookId={}, error={}", id, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 批量删除图书
     */
    @DeleteMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public ApiResponse<Void> batchDeleteBooks(@RequestBody List<Long> bookIds) {
        try {
            boolean success = bookService.batchDeleteBooks(bookIds);
            if (success) {
                log.info("批量删除图书成功: bookIds={}", bookIds);
                return ApiResponse.success("批量删除图书成功");
            } else {
                return ApiResponse.error("批量删除图书失败");
            }
        } catch (Exception e) {
            log.error("批量删除图书失败: bookIds={}, error={}", bookIds, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 更新图书状态
     */
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public ApiResponse<Void> updateBookStatus(@PathVariable @NotNull Long id, 
                                             @RequestBody Map<String, Integer> request) {
        try {
            Integer status = request.get("status");
            if (status == null) {
                return ApiResponse.paramError("状态参数不能为空");
            }
            
            boolean success = bookService.updateBookStatus(id, status);
            if (success) {
                log.info("更新图书状态成功: bookId={}, status={}", id, status);
                return ApiResponse.success("更新图书状态成功");
            } else {
                return ApiResponse.error("更新图书状态失败");
            }
        } catch (Exception e) {
            log.error("更新图书状态失败: bookId={}, error={}", id, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 批量更新图书状态
     */
    @PutMapping("/batch-status")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public ApiResponse<Void> batchUpdateBookStatus(@RequestBody Map<String, Object> request) {
        try {
            @SuppressWarnings("unchecked")
            List<Long> bookIds = (List<Long>) request.get("bookIds");
            Integer status = (Integer) request.get("status");
            
            if (bookIds == null || bookIds.isEmpty()) {
                return ApiResponse.paramError("图书ID列表不能为空");
            }
            if (status == null) {
                return ApiResponse.paramError("状态参数不能为空");
            }
            
            boolean success = bookService.batchUpdateBookStatus(bookIds, status);
            if (success) {
                log.info("批量更新图书状态成功: bookIds={}, status={}", bookIds, status);
                return ApiResponse.success("批量更新图书状态成功");
            } else {
                return ApiResponse.error("批量更新图书状态失败");
            }
        } catch (Exception e) {
            log.error("批量更新图书状态失败: error={}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 增加图书库存
     */
    @PutMapping("/{id}/add-stock")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public ApiResponse<Void> addBookStock(@PathVariable @NotNull Long id, 
                                         @RequestBody Map<String, Integer> request) {
        try {
            Integer quantity = request.get("quantity");
            if (quantity == null || quantity <= 0) {
                return ApiResponse.paramError("数量必须大于0");
            }
            
            boolean success = bookService.addBookStock(id, quantity);
            if (success) {
                log.info("增加图书库存成功: bookId={}, quantity={}", id, quantity);
                return ApiResponse.success("增加图书库存成功");
            } else {
                return ApiResponse.error("增加图书库存失败");
            }
        } catch (Exception e) {
            log.error("增加图书库存失败: bookId={}, error={}", id, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 减少图书库存
     */
    @PutMapping("/{id}/reduce-stock")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public ApiResponse<Void> reduceBookStock(@PathVariable @NotNull Long id, 
                                            @RequestBody Map<String, Integer> request) {
        try {
            Integer quantity = request.get("quantity");
            if (quantity == null || quantity <= 0) {
                return ApiResponse.paramError("数量必须大于0");
            }
            
            boolean success = bookService.reduceBookStock(id, quantity);
            if (success) {
                log.info("减少图书库存成功: bookId={}, quantity={}", id, quantity);
                return ApiResponse.success("减少图书库存成功");
            } else {
                return ApiResponse.error("减少图书库存失败");
            }
        } catch (Exception e) {
            log.error("减少图书库存失败: bookId={}, error={}", id, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 复制图书
     */
    @PostMapping("/{id}/copy")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public ApiResponse<Book> copyBook(@PathVariable @NotNull Long id, 
                                     @RequestBody Map<String, Integer> request) {
        try {
            Integer quantity = request.get("quantity");
            if (quantity == null || quantity <= 0) {
                return ApiResponse.paramError("数量必须大于0");
            }
            
            Book book = bookService.copyBook(id, quantity);
            log.info("复制图书成功: originalId={}, newId={}", id, book.getId());
            return ApiResponse.success(book, "复制图书成功");
        } catch (Exception e) {
            log.error("复制图书失败: bookId={}, error={}", id, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 获取热门图书
     */
    @GetMapping("/popular")
    public ApiResponse<List<Book>> getPopularBooks(@RequestParam(defaultValue = "10") Integer limit) {
        try {
            List<Book> books = bookService.getPopularBooks(limit);
            return ApiResponse.success(books);
        } catch (Exception e) {
            log.error("获取热门图书失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 获取新书推荐
     */
    @GetMapping("/new")
    public ApiResponse<List<Book>> getNewBooks(@RequestParam(defaultValue = "10") Integer limit) {
        try {
            List<Book> books = bookService.getNewBooks(limit);
            return ApiResponse.success(books);
        } catch (Exception e) {
            log.error("获取新书推荐失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 获取相关图书推荐
     */
    @GetMapping("/{id}/related")
    public ApiResponse<List<Book>> getRelatedBooks(@PathVariable @NotNull Long id, 
                                                  @RequestParam(defaultValue = "5") Integer limit) {
        try {
            List<Book> books = bookService.getRelatedBooks(id, limit);
            return ApiResponse.success(books);
        } catch (Exception e) {
            log.error("获取相关图书推荐失败: bookId={}, error={}", id, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 获取图书统计信息
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public ApiResponse<Map<String, Object>> getBookStatistics() {
        try {
            Map<String, Object> statistics = bookService.getBookStatistics();
            return ApiResponse.success(statistics);
        } catch (Exception e) {
            log.error("获取图书统计信息失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 按分类统计图书数量
     */
    @GetMapping("/statistics/category")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public ApiResponse<List<Map<String, Object>>> getBookStatisticsByCategory() {
        try {
            List<Map<String, Object>> statistics = bookService.getBookStatisticsByCategory();
            return ApiResponse.success(statistics);
        } catch (Exception e) {
            log.error("获取分类图书统计失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 获取图书借阅统计
     */
    @GetMapping("/{id}/borrow-statistics")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public ApiResponse<Map<String, Object>> getBookBorrowStatistics(@PathVariable @NotNull Long id) {
        try {
            Map<String, Object> statistics = bookService.getBookBorrowStatistics(id);
            return ApiResponse.success(statistics);
        } catch (Exception e) {
            log.error("获取图书借阅统计失败: bookId={}, error={}", id, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 检查ISBN是否存在
     */
    @GetMapping("/check-isbn")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public ApiResponse<Boolean> checkIsbn(@RequestParam String isbn) {
        try {
            boolean exists = bookService.isIsbnExists(isbn);
            return ApiResponse.success(!exists, exists ? "ISBN已存在" : "ISBN可用");
        } catch (Exception e) {
            log.error("检查ISBN失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 检查索书号是否存在
     */
    @GetMapping("/check-call-number")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public ApiResponse<Boolean> checkCallNumber(@RequestParam String callNumber) {
        try {
            boolean exists = bookService.isCallNumberExists(callNumber);
            return ApiResponse.success(!exists, exists ? "索书号已存在" : "索书号可用");
        } catch (Exception e) {
            log.error("检查索书号失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 生成索书号
     */
    @GetMapping("/generate-call-number")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public ApiResponse<String> generateCallNumber(@RequestParam Long categoryId) {
        try {
            String callNumber = bookService.generateCallNumber(categoryId);
            return ApiResponse.success(callNumber);
        } catch (Exception e) {
            log.error("生成索书号失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 下载导入模板
     */
    @GetMapping("/download-template")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public void downloadTemplate(HttpServletResponse response) {
        try {
            bookService.downloadTemplate(response);
        } catch (Exception e) {
            log.error("下载模板失败: {}", e.getMessage());
            throw new RuntimeException("下载模板失败: " + e.getMessage());
        }
    }

    /**
     * 下载示例数据
     */
    @GetMapping("/download-sample")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public void downloadSample(HttpServletResponse response) {
        try {
            bookService.downloadSample(response);
        } catch (Exception e) {
            log.error("下载示例数据失败: {}", e.getMessage());
            throw new RuntimeException("下载示例数据失败: " + e.getMessage());
        }
    }

    /**
     * 导出图书数据
     */
    @GetMapping("/export")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public void exportBooks(@ModelAttribute BookSearchRequest request, HttpServletResponse response) {
        try {
            bookService.exportBooks(request, response);
        } catch (Exception e) {
            log.error("导出图书数据失败: {}", e.getMessage());
            throw new RuntimeException("导出图书数据失败: " + e.getMessage());
        }
    }
}
