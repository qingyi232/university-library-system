package com.library.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.library.dto.BookDto;
import com.library.dto.BookSearchRequest;
import com.library.entity.Book;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

/**
 * 图书服务接口
 * 
 * @author Library Management System
 * @since 2025-01-18
 */
public interface BookService extends IService<Book> {

    /**
     * 获取图书分类列表
     */
    List<Map<String, Object>> getBookCategories();

    /**
     * 分页查询图书
     */
    IPage<Book> getBookPage(BookSearchRequest request);

    /**
     * 创建图书
     */
    Book createBook(BookDto bookDto);

    /**
     * 更新图书
     */
    Book updateBook(Long id, BookDto bookDto);

    /**
     * 删除图书
     */
    boolean deleteBook(Long id);

    /**
     * 批量删除图书
     */
    boolean batchDeleteBooks(List<Long> ids);

    /**
     * 根据ISBN查找图书
     */
    Book getBookByIsbn(String isbn);

    /**
     * 根据索书号查找图书
     */
    Book getBookByCallNumber(String callNumber);

    /**
     * 检查ISBN是否存在
     */
    boolean isIsbnExists(String isbn);

    /**
     * 检查索书号是否存在
     */
    boolean isCallNumberExists(String callNumber);

    /**
     * 搜索图书
     */
    IPage<Book> searchBooks(BookSearchRequest request);

    /**
     * 全文搜索图书
     */
    List<Book> fullTextSearch(String keyword, Integer limit);

    /**
     * 获取热门图书
     */
    List<Book> getPopularBooks(Integer limit);

    /**
     * 获取新书推荐
     */
    List<Book> getNewBooks(Integer limit);

    /**
     * 获取相关图书推荐
     */
    List<Book> getRelatedBooks(Long bookId, Integer limit);

    /**
     * 更新图书状态
     */
    boolean updateBookStatus(Long id, Integer status);

    /**
     * 批量更新图书状态
     */
    boolean batchUpdateBookStatus(List<Long> ids, Integer status);

    /**
     * 更新图书数量
     */
    boolean updateBookQuantity(Long bookId, Integer availableDelta, Integer borrowedDelta);

    /**
     * 增加图书库存
     */
    boolean addBookStock(Long bookId, Integer quantity);

    /**
     * 减少图书库存
     */
    boolean reduceBookStock(Long bookId, Integer quantity);

    /**
     * 检查图书是否可借
     */
    boolean isBookAvailable(Long bookId);

    /**
     * 检查图书是否可预约
     */
    boolean isBookReservable(Long bookId);

    /**
     * 获取图书统计信息
     */
    Map<String, Object> getBookStatistics();

    /**
     * 按分类统计图书数量
     */
    List<Map<String, Object>> getBookStatisticsByCategory();

    /**
     * 导入图书数据
     */
    Map<String, Object> importBooks(List<BookDto> books);

    /**
     * 导出图书数据
     */
    List<BookDto> exportBooks(BookSearchRequest request);

    /**
     * 复制图书
     */
    Book copyBook(Long id, Integer quantity);

    /**
     * 获取图书详情（包含统计信息）
     */
    Book getBookDetail(Long id);

    /**
     * 获取图书借阅历史统计
     */
    Map<String, Object> getBookBorrowStatistics(Long bookId);

    /**
     * 自动生成索书号
     */
    String generateCallNumber(Long categoryId);

    /**
     * 验证图书数据
     */
    Map<String, String> validateBookData(BookDto bookDto);

    /**
     * 按分类统计图书数量
     */
    long countByCategory(Long categoryId);

    /**
     * 根据分类获取图书列表
     */
    List<Book> getBooksByCategory(Long categoryId, String sortType, Integer limit);

    /**
     * 下载导入模板
     */
    void downloadTemplate(HttpServletResponse response);

    /**
     * 下载示例数据
     */
    void downloadSample(HttpServletResponse response);

    /**
     * 导出图书数据到Excel
     */
    void exportBooks(BookSearchRequest request, HttpServletResponse response);
}
