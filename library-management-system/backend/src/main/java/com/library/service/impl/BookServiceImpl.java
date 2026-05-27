package com.library.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.library.dto.BookDto;
import com.library.dto.BookSearchRequest;
import com.library.entity.Book;
import com.library.entity.BookCategory;
import com.library.mapper.BookMapper;
import com.library.service.BookCategoryService;
import com.library.service.BookService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.servlet.http.HttpServletResponse;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 图书服务实现类
 * 
 * @author Library Management System
 * @since 2025-01-18
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BookServiceImpl extends ServiceImpl<BookMapper, Book> implements BookService {

    private final BookMapper bookMapper;
    private final BookCategoryService categoryService;

    @Override
    public List<Map<String, Object>> getBookCategories() {
        List<BookCategory> categories = categoryService.list();
        return categories.stream()
                .map(category -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", category.getId());
                    map.put("name", category.getName());
                    map.put("code", category.getCode());
                    map.put("parentId", category.getParentId());
                    map.put("level", category.getLevel());
                    map.put("sort", category.getSort());
                    return map;
                })
                .collect(Collectors.toList());
    }

    @Override
    public IPage<Book> getBookPage(BookSearchRequest request) {
        Page<Book> page = new Page<>(request.getCurrent(), request.getSize());
        return bookMapper.selectBookPage(page, 
                request.getKeyword(),
                request.getCategoryId(),
                request.getStatus(),
                request.getLocation(),
                request.getAvailableOnly());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Book createBook(BookDto bookDto) {
        // 验证数据
        Map<String, String> validationErrors = validateBookData(bookDto);
        if (!validationErrors.isEmpty()) {
            throw new RuntimeException("图书数据验证失败: " + validationErrors.toString());
        }

        // 检查ISBN是否存在
        if (StringUtils.hasText(bookDto.getIsbn()) && isIsbnExists(bookDto.getIsbn())) {
            throw new RuntimeException("ISBN已存在");
        }

        // 检查索书号是否存在
        if (StringUtils.hasText(bookDto.getCallNumber()) && isCallNumberExists(bookDto.getCallNumber())) {
            throw new RuntimeException("索书号已存在");
        }

        // 验证分类是否存在
        BookCategory category = categoryService.getById(bookDto.getCategoryId());
        if (category == null) {
            throw new RuntimeException("图书分类不存在");
        }

        Book book = new Book();
        BeanUtils.copyProperties(bookDto, book);
        
        // 设置默认值
        book.setAvailableQuantity(book.getTotalQuantity());
        book.setBorrowedQuantity(0);
        book.setReservedQuantity(0);
        book.setStatus(Book.Status.NORMAL);
        book.setCreatedTime(LocalDateTime.now());
        book.setUpdatedTime(LocalDateTime.now());

        // 自动生成索书号（如果未提供）
        if (!StringUtils.hasText(book.getCallNumber())) {
            book.setCallNumber(generateCallNumber(bookDto.getCategoryId()));
        }

        if (save(book)) {
            log.info("创建图书成功: {}", book.getTitle());
            return book;
        } else {
            throw new RuntimeException("创建图书失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Book updateBook(Long id, BookDto bookDto) {
        Book existingBook = getById(id);
        if (existingBook == null) {
            throw new RuntimeException("图书不存在");
        }

        // 验证数据
        Map<String, String> validationErrors = validateBookData(bookDto);
        if (!validationErrors.isEmpty()) {
            throw new RuntimeException("图书数据验证失败: " + validationErrors.toString());
        }

        // 检查ISBN是否被其他图书使用
        if (StringUtils.hasText(bookDto.getIsbn())) {
            Book isbnBook = getBookByIsbn(bookDto.getIsbn());
            if (isbnBook != null && !isbnBook.getId().equals(id)) {
                throw new RuntimeException("ISBN已被其他图书使用");
            }
        }

        // 检查索书号是否被其他图书使用
        if (StringUtils.hasText(bookDto.getCallNumber())) {
            Book callNumberBook = getBookByCallNumber(bookDto.getCallNumber());
            if (callNumberBook != null && !callNumberBook.getId().equals(id)) {
                throw new RuntimeException("索书号已被其他图书使用");
            }
        }

        // 验证分类是否存在
        BookCategory category = categoryService.getById(bookDto.getCategoryId());
        if (category == null) {
            throw new RuntimeException("图书分类不存在");
        }

        // 更新字段（保留数量相关字段）
        existingBook.setIsbn(bookDto.getIsbn());
        existingBook.setTitle(bookDto.getTitle());
        existingBook.setSubtitle(bookDto.getSubtitle());
        existingBook.setAuthor(bookDto.getAuthor());
        existingBook.setTranslator(bookDto.getTranslator());
        existingBook.setPublisher(bookDto.getPublisher());
        existingBook.setPublishDate(bookDto.getPublishDate());
        existingBook.setPages(bookDto.getPages());
        existingBook.setPrice(bookDto.getPrice());
        existingBook.setBinding(bookDto.getBinding());
        existingBook.setLanguage(bookDto.getLanguage());
        existingBook.setCategoryId(bookDto.getCategoryId());
        existingBook.setCallNumber(bookDto.getCallNumber());
        existingBook.setLocation(bookDto.getLocation());
        existingBook.setCoverUrl(bookDto.getCoverUrl());
        existingBook.setSummary(bookDto.getSummary());
        existingBook.setKeywords(bookDto.getKeywords());
        existingBook.setUpdatedTime(LocalDateTime.now());

        // 如果总数量发生变化，需要更新可借数量
        if (!existingBook.getTotalQuantity().equals(bookDto.getTotalQuantity())) {
            int delta = bookDto.getTotalQuantity() - existingBook.getTotalQuantity();
            existingBook.setTotalQuantity(bookDto.getTotalQuantity());
            existingBook.setAvailableQuantity(existingBook.getAvailableQuantity() + delta);
        }

        if (updateById(existingBook)) {
            log.info("更新图书成功: {}", existingBook.getTitle());
            return existingBook;
        } else {
            throw new RuntimeException("更新图书失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteBook(Long id) {
        Book book = getById(id);
        if (book == null) {
            throw new RuntimeException("图书不存在");
        }

        // 检查是否有未归还的借阅记录
        if (book.getBorrowedQuantity() > 0) {
            throw new RuntimeException("该图书有未归还的借阅记录，无法删除");
        }

        if (removeById(id)) {
            log.info("删除图书成功: {}", book.getTitle());
            return true;
        }
        return false;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchDeleteBooks(List<Long> ids) {
        // 检查所有图书是否可以删除
        for (Long id : ids) {
            Book book = getById(id);
            if (book != null && book.getBorrowedQuantity() > 0) {
                throw new RuntimeException("存在图书有未归还的借阅记录，无法批量删除");
            }
        }

        if (removeByIds(ids)) {
            log.info("批量删除图书成功: {}", ids);
            return true;
        }
        return false;
    }

    @Override
    public Book getBookByIsbn(String isbn) {
        return bookMapper.findByIsbn(isbn);
    }

    @Override
    public Book getBookByCallNumber(String callNumber) {
        return bookMapper.findByCallNumber(callNumber);
    }

    @Override
    public boolean isIsbnExists(String isbn) {
        return getBookByIsbn(isbn) != null;
    }

    @Override
    public boolean isCallNumberExists(String callNumber) {
        return getBookByCallNumber(callNumber) != null;
    }

    @Override
    public IPage<Book> searchBooks(BookSearchRequest request) {
        return getBookPage(request);
    }

    @Override
    public List<Book> fullTextSearch(String keyword, Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 20;
        }
        return bookMapper.fullTextSearch(keyword, limit);
    }

    @Override
    public List<Book> getPopularBooks(Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 10;
        }
        
        // 使用QueryWrapper直接查询，避免Mapper问题
        QueryWrapper<Book> wrapper = new QueryWrapper<>();
        wrapper.eq("deleted", 0)
               .eq("status", 1)  // 使用整数而不是枚举
               .orderByDesc("borrowed_quantity")
               .last("LIMIT " + limit);
        
        List<Book> books = list(wrapper);
        log.info("查询到热门图书数量: {}", books.size());
        return books;
    }

    @Override
    public List<Book> getNewBooks(Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 10;
        }
        
        // 使用QueryWrapper直接查询
        QueryWrapper<Book> wrapper = new QueryWrapper<>();
        wrapper.eq("deleted", 0)
               .eq("status", 1)  // 使用整数而不是枚举
               .orderByDesc("created_time")
               .last("LIMIT " + limit);
        
        List<Book> books = list(wrapper);
        log.info("查询到最新图书数量: {}", books.size());
        return books;
    }

    @Override
    public List<Book> getRelatedBooks(Long bookId, Integer limit) {
        Book book = getById(bookId);
        if (book == null) {
            return new ArrayList<>();
        }

        if (limit == null || limit <= 0) {
            limit = 5;
        }

        // 根据分类和作者推荐相关图书
        QueryWrapper<Book> wrapper = new QueryWrapper<>();
        wrapper.eq("category_id", book.getCategoryId())
               .eq("status", 1)
               .ne("id", bookId)
               .eq("deleted", 0)
               .orderByDesc("updated_time")
               .last("LIMIT " + limit);

        return list(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateBookStatus(Long id, Integer status) {
        Book book = getById(id);
        if (book == null) {
            throw new RuntimeException("图书不存在");
        }

        Book.Status[] statuses = Book.Status.values();
        if (status < 0 || status >= statuses.length) {
            throw new RuntimeException("无效的图书状态值: " + status);
        }
        book.setStatus(statuses[status]);
        book.setUpdatedTime(LocalDateTime.now());

        if (updateById(book)) {
            log.info("更新图书状态成功: bookId={}, status={}", id, status);
            return true;
        }
        return false;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchUpdateBookStatus(List<Long> ids, Integer status) {
        int result = bookMapper.batchUpdateStatus(ids, status);
        
        if (result > 0) {
            log.info("批量更新图书状态成功: bookIds={}, status={}", ids, status);
            return true;
        }
        return false;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateBookQuantity(Long bookId, Integer availableDelta, Integer borrowedDelta) {
        log.info(">>> updateBookQuantity 被调用: bookId={}, availableDelta={}, borrowedDelta={}", 
            bookId, availableDelta, borrowedDelta);
        
        int result = bookMapper.updateBookQuantity(bookId, availableDelta, borrowedDelta);
        
        log.info(">>> updateBookQuantity SQL执行结果: 影响行数={}", result);
        
        if (result > 0) {
            log.info("更新图书数量成功: bookId={}, availableDelta={}, borrowedDelta={}", 
                    bookId, availableDelta, borrowedDelta);
            return true;
        }
        return false;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addBookStock(Long bookId, Integer quantity) {
        Book book = getById(bookId);
        if (book == null) {
            throw new RuntimeException("图书不存在");
        }

        book.setTotalQuantity(book.getTotalQuantity() + quantity);
        book.setAvailableQuantity(book.getAvailableQuantity() + quantity);
        book.setUpdatedTime(LocalDateTime.now());

        if (updateById(book)) {
            log.info("增加图书库存成功: bookId={}, quantity={}", bookId, quantity);
            return true;
        }
        return false;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean reduceBookStock(Long bookId, Integer quantity) {
        Book book = getById(bookId);
        if (book == null) {
            throw new RuntimeException("图书不存在");
        }

        if (book.getAvailableQuantity() < quantity) {
            throw new RuntimeException("可用库存不足");
        }

        book.setTotalQuantity(book.getTotalQuantity() - quantity);
        book.setAvailableQuantity(book.getAvailableQuantity() - quantity);
        book.setUpdatedTime(LocalDateTime.now());

        if (updateById(book)) {
            log.info("减少图书库存成功: bookId={}, quantity={}", bookId, quantity);
            return true;
        }
        return false;
    }

    @Override
    public boolean isBookAvailable(Long bookId) {
        Book book = getById(bookId);
        return book != null && book.isAvailableForBorrow();
    }

    @Override
    public boolean isBookReservable(Long bookId) {
        Book book = getById(bookId);
        return book != null && book.isAvailableForReservation();
    }

    @Override
    public Map<String, Object> getBookStatistics() {
        return bookMapper.getBookStatistics();
    }

    @Override
    public List<Map<String, Object>> getBookStatisticsByCategory() {
        return bookMapper.countBooksByCategory();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> importBooks(List<BookDto> books) {
        Map<String, Object> result = new HashMap<>();
        int successCount = 0;
        int failCount = 0;
        List<String> errors = new ArrayList<>();

        for (BookDto bookDto : books) {
            try {
                createBook(bookDto);
                successCount++;
            } catch (Exception e) {
                failCount++;
                errors.add("导入图书失败: " + bookDto.getTitle() + " - " + e.getMessage());
            }
        }

        result.put("successCount", successCount);
        result.put("failCount", failCount);
        result.put("errors", errors);

        log.info("导入图书完成: 成功{}本, 失败{}本", successCount, failCount);
        return result;
    }

    @Override
    public List<BookDto> exportBooks(BookSearchRequest request) {
        IPage<Book> page = getBookPage(request);
        return page.getRecords().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Book copyBook(Long id, Integer quantity) {
        Book originalBook = getById(id);
        if (originalBook == null) {
            throw new RuntimeException("原图书不存在");
        }

        Book newBook = new Book();
        BeanUtils.copyProperties(originalBook, newBook);
        newBook.setId(null);
        newBook.setTotalQuantity(quantity);
        newBook.setAvailableQuantity(quantity);
        newBook.setBorrowedQuantity(0);
        newBook.setReservedQuantity(0);
        newBook.setCallNumber(generateCallNumber(originalBook.getCategoryId()));
        newBook.setCreatedTime(LocalDateTime.now());
        newBook.setUpdatedTime(LocalDateTime.now());

        if (save(newBook)) {
            log.info("复制图书成功: {} -> {}", originalBook.getTitle(), newBook.getId());
            return newBook;
        } else {
            throw new RuntimeException("复制图书失败");
        }
    }

    @Override
    public Book getBookDetail(Long id) {
        Book book = getById(id);
        if (book == null) {
            return null;
        }

        // 可以在这里添加额外的统计信息
        return book;
    }

    @Override
    public Map<String, Object> getBookBorrowStatistics(Long bookId) {
        // TODO: 实现图书借阅统计
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("totalBorrows", 0);
        statistics.put("currentBorrows", 0);
        statistics.put("averageBorrowDays", 0);
        return statistics;
    }

    @Override
    public String generateCallNumber(Long categoryId) {
        BookCategory category = categoryService.getById(categoryId);
        if (category == null) {
            return "UNKNOWN";
        }

        // 生成索书号：分类编码 + 序号
        String prefix = category.getCode();
        
        // 查找该分类下的最大序号
        QueryWrapper<Book> wrapper = new QueryWrapper<>();
        wrapper.eq("category_id", categoryId)
               .eq("deleted", 0)
               .like("call_number", prefix)
               .orderByDesc("call_number")
               .last("LIMIT 1");

        Book lastBook = getOne(wrapper);
        int nextNumber = 1;

        if (lastBook != null && StringUtils.hasText(lastBook.getCallNumber())) {
            String callNumber = lastBook.getCallNumber();
            String numberPart = callNumber.substring(prefix.length());
            try {
                nextNumber = Integer.parseInt(numberPart) + 1;
            } catch (NumberFormatException e) {
                // 如果解析失败，从1开始
                nextNumber = 1;
            }
        }

        return prefix + String.format("%04d", nextNumber);
    }

    @Override
    public Map<String, String> validateBookData(BookDto bookDto) {
        Map<String, String> errors = new HashMap<>();

        if (!StringUtils.hasText(bookDto.getTitle())) {
            errors.put("title", "书名不能为空");
        }

        if (!StringUtils.hasText(bookDto.getAuthor())) {
            errors.put("author", "作者不能为空");
        }

        if (!StringUtils.hasText(bookDto.getPublisher())) {
            errors.put("publisher", "出版社不能为空");
        }

        if (bookDto.getCategoryId() == null) {
            errors.put("categoryId", "图书分类不能为空");
        }

        if (bookDto.getTotalQuantity() == null || bookDto.getTotalQuantity() < 1) {
            errors.put("totalQuantity", "总数量必须大于0");
        }

        return errors;
    }

    /**
     * 转换为DTO
     */
    private BookDto convertToDto(Book book) {
        BookDto dto = new BookDto();
        BeanUtils.copyProperties(book, dto);
        return dto;
    }

    @Override
    public long countByCategory(Long categoryId) {
        QueryWrapper<Book> wrapper = new QueryWrapper<>();
        wrapper.eq("category_id", categoryId)
               .eq("deleted", 0);
        return count(wrapper);
    }

    @Override
    public List<Book> getBooksByCategory(Long categoryId, String sortType, Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 12;
        }
        
        QueryWrapper<Book> wrapper = new QueryWrapper<>();
        wrapper.eq("category_id", categoryId)
               .eq("deleted", 0)
               .eq("status", 1);  // 正常状态
        
        // 根据排序类型排序
        if ("hot".equals(sortType)) {
            wrapper.orderByDesc("borrowed_quantity");  // 按借阅次数排序
        } else {
            wrapper.orderByDesc("created_time");  // 按创建时间排序（最新）
        }
        
        wrapper.last("LIMIT " + limit);
        
        List<Book> books = list(wrapper);
        log.info("查询分类{}的图书数量: {}, 排序类型: {}", categoryId, books.size(), sortType);
        return books;
    }

    @Override
    public void downloadTemplate(HttpServletResponse response) {
        try {
            // 创建工作簿
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("图书导入模板");

            // 创建标题行样式
            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            // 创建标题行
            Row headerRow = sheet.createRow(0);
            String[] headers = {"图书标题*", "作者*", "出版社*", "ISBN", "图书分类*", "总数量*", 
                              "价格", "出版日期", "馆藏位置", "索书号", "图书简介", "图书状态"};
            
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 4000);
            }

            // 创建说明行
            Row noteRow = sheet.createRow(1);
            Cell noteCell = noteRow.createCell(0);
            noteCell.setCellValue("说明：带*为必填项。图书分类填写分类名称（如：计算机技术）。图书状态：1-正常，0-停用，2-维护中（默认为1）");
            
            // 设置响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename=" + 
                             URLEncoder.encode("图书导入模板.xlsx", "UTF-8"));

            // 写入响应
            workbook.write(response.getOutputStream());
            response.getOutputStream().flush();
            workbook.close();
            
            log.info("下载图书导入模板成功");
        } catch (Exception e) {
            log.error("下载图书导入模板失败: {}", e.getMessage(), e);
            throw new RuntimeException("下载模板失败: " + e.getMessage());
        }
    }

    @Override
    public void downloadSample(HttpServletResponse response) {
        try {
            // 创建工作簿
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("图书示例数据");

            // 创建标题行样式
            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            // 创建数据行样式
            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderTop(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);

            // 创建标题行
            Row headerRow = sheet.createRow(0);
            String[] headers = {"图书标题*", "作者*", "出版社*", "ISBN", "图书分类*", "总数量*", 
                              "价格", "出版日期", "馆藏位置", "索书号", "图书简介", "图书状态"};
            
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 4000);
            }

            // 添加示例数据
            String[][] sampleData = {
                {"Java核心技术 卷I", "Cay S. Horstmann", "机械工业出版社", "9787111689637", "计算机技术", "5", 
                 "128.00", "2023-01-01", "A区1楼", "", "Java编程经典教材，适合初学者和进阶者", "1"},
                {"Spring Boot实战", "Craig Walls", "人民邮电出版社", "9787115567614", "计算机技术", "3", 
                 "89.00", "2023-03-15", "A区1楼", "", "Spring Boot框架实战指南", "1"},
                {"Vue.js设计与实现", "霍春阳", "人民邮电出版社", "9787115628220", "计算机技术", "6", 
                 "99.00", "2023-05-20", "A区1楼", "", "深入理解Vue.js框架设计原理", "1"},
                {"算法导论（第4版）", "Thomas H. Cormen", "机械工业出版社", "9787111407010", "计算机技术", "10", 
                 "128.00", "2022-12-01", "A区2楼", "", "算法领域的经典教材", "1"},
                {"深入理解计算机系统", "Randal E. Bryant", "机械工业出版社", "9787111544937", "计算机技术", "7", 
                 "139.00", "2023-02-10", "A区2楼", "", "计算机系统底层原理详解", "1"}
            };

            for (int i = 0; i < sampleData.length; i++) {
                Row row = sheet.createRow(i + 1);
                for (int j = 0; j < sampleData[i].length; j++) {
                    Cell cell = row.createCell(j);
                    cell.setCellValue(sampleData[i][j]);
                    cell.setCellStyle(dataStyle);
                }
            }

            // 设置响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename=" + 
                             URLEncoder.encode("图书示例数据.xlsx", "UTF-8"));

            // 写入响应
            workbook.write(response.getOutputStream());
            response.getOutputStream().flush();
            workbook.close();
            
            log.info("下载图书示例数据成功");
        } catch (Exception e) {
            log.error("下载图书示例数据失败: {}", e.getMessage(), e);
            throw new RuntimeException("下载示例数据失败: " + e.getMessage());
        }
    }

    @Override
    public void exportBooks(BookSearchRequest request, HttpServletResponse response) {
        try {
            // 查询要导出的图书数据
            QueryWrapper<Book> wrapper = new QueryWrapper<>();
            wrapper.eq("deleted", 0);
            
            // 应用搜索条件
            if (StringUtils.hasText(request.getKeyword())) {
                wrapper.and(w -> w.like("title", request.getKeyword())
                                 .or().like("author", request.getKeyword())
                                 .or().like("isbn", request.getKeyword()));
            }
            
            if (request.getCategoryId() != null) {
                wrapper.eq("category_id", request.getCategoryId());
            }
            
            if (request.getStatus() != null) {
                wrapper.eq("status", request.getStatus());
            }
            
            // 排序
            if (StringUtils.hasText(request.getSortField())) {
                if ("desc".equalsIgnoreCase(request.getSortOrder())) {
                    wrapper.orderByDesc(request.getSortField());
                } else {
                    wrapper.orderByAsc(request.getSortField());
                }
            } else {
                wrapper.orderByDesc("updated_time");
            }

            List<Book> books = list(wrapper);
            
            // 创建工作簿
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("图书数据");

            // 创建标题行样式
            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            // 创建数据行样式
            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderTop(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);

            // 创建标题行
            Row headerRow = sheet.createRow(0);
            String[] headers = {"ID", "图书标题", "作者", "出版社", "ISBN", "图书分类", "总数量", 
                              "可借数量", "已借数量", "价格", "出版日期", "馆藏位置", "索书号", 
                              "图书简介", "图书状态", "创建时间", "更新时间"};
            
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 4000);
            }

            // 填充数据
            DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            
            for (int i = 0; i < books.size(); i++) {
                Book book = books.get(i);
                Row row = sheet.createRow(i + 1);
                
                // ID
                Cell cell0 = row.createCell(0);
                cell0.setCellValue(book.getId());
                cell0.setCellStyle(dataStyle);
                
                // 图书标题
                Cell cell1 = row.createCell(1);
                cell1.setCellValue(book.getTitle());
                cell1.setCellStyle(dataStyle);
                
                // 作者
                Cell cell2 = row.createCell(2);
                cell2.setCellValue(book.getAuthor());
                cell2.setCellStyle(dataStyle);
                
                // 出版社
                Cell cell3 = row.createCell(3);
                cell3.setCellValue(book.getPublisher());
                cell3.setCellStyle(dataStyle);
                
                // ISBN
                Cell cell4 = row.createCell(4);
                cell4.setCellValue(book.getIsbn() != null ? book.getIsbn() : "");
                cell4.setCellStyle(dataStyle);
                
                // 图书分类 - 通过categoryId查询分类名称
                Cell cell5 = row.createCell(5);
                String categoryName = "";
                if (book.getCategoryId() != null) {
                    BookCategory category = categoryService.getById(book.getCategoryId());
                    if (category != null) {
                        categoryName = category.getName();
                    }
                }
                cell5.setCellValue(categoryName);
                cell5.setCellStyle(dataStyle);
                
                // 总数量
                Cell cell6 = row.createCell(6);
                cell6.setCellValue(book.getTotalQuantity());
                cell6.setCellStyle(dataStyle);
                
                // 可借数量
                Cell cell7 = row.createCell(7);
                cell7.setCellValue(book.getAvailableQuantity());
                cell7.setCellStyle(dataStyle);
                
                // 已借数量
                Cell cell8 = row.createCell(8);
                cell8.setCellValue(book.getBorrowedQuantity());
                cell8.setCellStyle(dataStyle);
                
                // 价格
                Cell cell9 = row.createCell(9);
                cell9.setCellValue(book.getPrice() != null ? book.getPrice().doubleValue() : 0.0);
                cell9.setCellStyle(dataStyle);
                
                // 出版日期
                Cell cell10 = row.createCell(10);
                cell10.setCellValue(book.getPublishDate() != null ? book.getPublishDate().format(dateFormatter) : "");
                cell10.setCellStyle(dataStyle);
                
                // 馆藏位置
                Cell cell11 = row.createCell(11);
                cell11.setCellValue(book.getLocation() != null ? book.getLocation() : "");
                cell11.setCellStyle(dataStyle);
                
                // 索书号
                Cell cell12 = row.createCell(12);
                cell12.setCellValue(book.getCallNumber() != null ? book.getCallNumber() : "");
                cell12.setCellStyle(dataStyle);
                
                // 图书简介 - 使用summary字段
                Cell cell13 = row.createCell(13);
                cell13.setCellValue(book.getSummary() != null ? book.getSummary() : "");
                cell13.setCellStyle(dataStyle);
                
                // 图书状态 - 使用枚举的getCode()方法
                Cell cell14 = row.createCell(14);
                String statusText = "未知";
                if (book.getStatus() != null) {
                    int statusCode = book.getStatus().getCode();
                    statusText = statusCode == 1 ? "正常" : (statusCode == 0 ? "停用" : "维护中");
                }
                cell14.setCellValue(statusText);
                cell14.setCellStyle(dataStyle);
                
                // 创建时间
                Cell cell15 = row.createCell(15);
                cell15.setCellValue(book.getCreatedTime() != null ? book.getCreatedTime().format(dateTimeFormatter) : "");
                cell15.setCellStyle(dataStyle);
                
                // 更新时间
                Cell cell16 = row.createCell(16);
                cell16.setCellValue(book.getUpdatedTime() != null ? book.getUpdatedTime().format(dateTimeFormatter) : "");
                cell16.setCellStyle(dataStyle);
            }

            // 设置响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("UTF-8");
            String fileName = "图书数据_" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date()) + ".xlsx";
            response.setHeader("Content-Disposition", "attachment; filename=" + 
                             URLEncoder.encode(fileName, "UTF-8"));

            // 写入响应
            workbook.write(response.getOutputStream());
            response.getOutputStream().flush();
            workbook.close();
            
            log.info("导出图书数据成功，共导出{}条记录", books.size());
        } catch (Exception e) {
            log.error("导出图书数据失败: {}", e.getMessage(), e);
            throw new RuntimeException("导出数据失败: " + e.getMessage());
        }
    }
}
