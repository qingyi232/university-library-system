package com.library.service;

import com.library.dto.BookDto.*;
import com.library.entity.Book;
import com.library.entity.BookCategory;
import com.library.entity.enums.BookStatus;
import com.library.mapper.BookMapper;
import com.library.mapper.BookCategoryMapper;
import com.library.service.impl.BookServiceImpl;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * 图书服务测试
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("图书服务测试")
class BookServiceTest {

    @Mock
    private BookMapper bookMapper;

    @Mock
    private BookCategoryMapper categoryMapper;

    @InjectMocks
    private BookServiceImpl bookService;

    private Book testBook;
    private BookCategory testCategory;
    private BookDto testBookDto;

    @BeforeEach
    void setUp() {
        // 准备测试分类
        testCategory = new BookCategory();
        testCategory.setId(1L);
        testCategory.setName("计算机科学");
        testCategory.setCode("CS");
        testCategory.setLevel(1);

        // 准备测试图书
        testBook = new Book();
        testBook.setId(1L);
        testBook.setTitle("Java核心技术");
        testBook.setSubtitle("第12版");
        testBook.setAuthor("Cay S. Horstmann");
        testBook.setPublisher("机械工业出版社");
        testBook.setIsbn("9787111689637");
        testBook.setCategoryId(1L);
        testBook.setTotalQuantity(10);
        testBook.setAvailableQuantity(8);
        testBook.setBorrowedQuantity(2);
        testBook.setPrice(new BigDecimal("128.00"));
        testBook.setStatus(BookStatus.NORMAL);
        testBook.setLocation("A区1楼");
        testBook.setCreatedTime(LocalDateTime.now());

        // 准备DTO
        testBookDto = new BookDto();
        testBookDto.setTitle("新图书标题");
        testBookDto.setAuthor("新作者");
        testBookDto.setPublisher("新出版社");
        testBookDto.setIsbn("9787111111111");
        testBookDto.setCategoryId(1L);
        testBookDto.setTotalQuantity(5);
        testBookDto.setPrice(new BigDecimal("99.00"));
        testBookDto.setLocation("B区2楼");
    }

    @Test
    @DisplayName("创建图书 - 成功")
    void testCreateBook_Success() {
        // Given
        when(categoryMapper.selectById(1L)).thenReturn(testCategory);
        when(bookMapper.selectOne(any())).thenReturn(null); // ISBN不存在
        when(bookMapper.insert(any(Book.class))).thenReturn(1);

        // When
        Long bookId = bookService.createBook(testBookDto);

        // Then
        assertNotNull(bookId);
        verify(categoryMapper).selectById(1L);
        verify(bookMapper).selectOne(any());
        verify(bookMapper).insert(any(Book.class));
    }

    @Test
    @DisplayName("创建图书 - ISBN已存在")
    void testCreateBook_IsbnExists() {
        // Given
        when(categoryMapper.selectById(1L)).thenReturn(testCategory);
        when(bookMapper.selectOne(any())).thenReturn(testBook); // ISBN已存在

        // When & Then
        Exception exception = assertThrows(RuntimeException.class, () -> {
            bookService.createBook(testBookDto);
        });
        
        assertTrue(exception.getMessage().contains("ISBN已存在"));
        verify(categoryMapper).selectById(1L);
        verify(bookMapper).selectOne(any());
        verify(bookMapper, never()).insert(any(Book.class));
    }

    @Test
    @DisplayName("创建图书 - 分类不存在")
    void testCreateBook_CategoryNotExists() {
        // Given
        when(categoryMapper.selectById(1L)).thenReturn(null); // 分类不存在

        // When & Then
        Exception exception = assertThrows(RuntimeException.class, () -> {
            bookService.createBook(testBookDto);
        });
        
        assertTrue(exception.getMessage().contains("图书分类不存在"));
        verify(categoryMapper).selectById(1L);
        verify(bookMapper, never()).selectOne(any());
        verify(bookMapper, never()).insert(any(Book.class));
    }

    @Test
    @DisplayName("根据ID获取图书")
    void testGetBookById() {
        // Given
        when(bookMapper.selectById(1L)).thenReturn(testBook);

        // When
        Book result = bookService.getBookById(1L);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Java核心技术", result.getTitle());
        assertEquals("Cay S. Horstmann", result.getAuthor());
        
        verify(bookMapper).selectById(1L);
    }

    @Test
    @DisplayName("更新图书信息")
    void testUpdateBook() {
        // Given
        testBookDto.setId(1L);
        testBookDto.setTitle("更新后的标题");
        
        when(bookMapper.selectById(1L)).thenReturn(testBook);
        when(categoryMapper.selectById(1L)).thenReturn(testCategory);
        when(bookMapper.updateById(any(Book.class))).thenReturn(1);

        // When
        assertDoesNotThrow(() -> {
            bookService.updateBook(testBookDto);
        });

        // Then
        verify(bookMapper).selectById(1L);
        verify(categoryMapper).selectById(1L);
        verify(bookMapper).updateById(any(Book.class));
    }

    @Test
    @DisplayName("删除图书")
    void testDeleteBook() {
        // Given
        when(bookMapper.selectById(1L)).thenReturn(testBook);
        when(bookMapper.deleteById(1L)).thenReturn(1);

        // When
        assertDoesNotThrow(() -> {
            bookService.deleteBook(1L);
        });

        // Then
        verify(bookMapper).selectById(1L);
        verify(bookMapper).deleteById(1L);
    }

    @Test
    @DisplayName("删除图书 - 图书不存在")
    void testDeleteBook_NotExists() {
        // Given
        when(bookMapper.selectById(1L)).thenReturn(null);

        // When & Then
        Exception exception = assertThrows(RuntimeException.class, () -> {
            bookService.deleteBook(1L);
        });
        
        assertTrue(exception.getMessage().contains("图书不存在"));
        verify(bookMapper).selectById(1L);
        verify(bookMapper, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("删除图书 - 图书已被借阅")
    void testDeleteBook_HasBorrowedBooks() {
        // Given
        testBook.setBorrowedQuantity(3); // 有图书被借阅
        when(bookMapper.selectById(1L)).thenReturn(testBook);

        // When & Then
        Exception exception = assertThrows(RuntimeException.class, () -> {
            bookService.deleteBook(1L);
        });
        
        assertTrue(exception.getMessage().contains("图书已被借阅，无法删除"));
        verify(bookMapper).selectById(1L);
        verify(bookMapper, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("分页搜索图书")
    void testSearchBooks() {
        // Given
        BookSearchRequest request = new BookSearchRequest();
        request.setKeyword("Java");
        request.setCategoryId(1L);
        request.setCurrent(1);
        request.setSize(10);

        List<Book> books = Arrays.asList(testBook);
        Page<Book> page = new Page<>(1, 10);
        page.setRecords(books);
        page.setTotal(1);

        when(bookMapper.selectPage(any(), any())).thenReturn(page);

        // When
        IPage<Book> result = bookService.searchBooks(request);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotal());
        assertEquals(1, result.getRecords().size());
        assertEquals("Java核心技术", result.getRecords().get(0).getTitle());
        
        verify(bookMapper).selectPage(any(), any());
    }

    @Test
    @DisplayName("更新图书库存")
    void testUpdateBookStock() {
        // Given
        when(bookMapper.selectById(1L)).thenReturn(testBook);
        when(bookMapper.updateById(any(Book.class))).thenReturn(1);

        // When - 借出一本书
        assertDoesNotThrow(() -> {
            bookService.updateBookStock(1L, -1);
        });

        // Then
        verify(bookMapper).selectById(1L);
        verify(bookMapper).updateById(any(Book.class));
        assertEquals(7, testBook.getAvailableQuantity()); // 8-1=7
        assertEquals(3, testBook.getBorrowedQuantity());  // 2+1=3
    }

    @Test
    @DisplayName("更新图书库存 - 库存不足")
    void testUpdateBookStock_InsufficientStock() {
        // Given
        testBook.setAvailableQuantity(2);
        when(bookMapper.selectById(1L)).thenReturn(testBook);

        // When & Then - 尝试借出5本书
        Exception exception = assertThrows(RuntimeException.class, () -> {
            bookService.updateBookStock(1L, -5);
        });
        
        assertTrue(exception.getMessage().contains("库存不足"));
        verify(bookMapper).selectById(1L);
        verify(bookMapper, never()).updateById(any(Book.class));
    }

    @Test
    @DisplayName("检查图书是否可借")
    void testIsBookAvailable() {
        // Given
        when(bookMapper.selectById(1L)).thenReturn(testBook);

        // When
        boolean isAvailable = bookService.isBookAvailable(1L);

        // Then
        assertTrue(isAvailable);
        verify(bookMapper).selectById(1L);
    }

    @Test
    @DisplayName("检查图书是否可借 - 图书不存在")
    void testIsBookAvailable_BookNotExists() {
        // Given
        when(bookMapper.selectById(1L)).thenReturn(null);

        // When
        boolean isAvailable = bookService.isBookAvailable(1L);

        // Then
        assertFalse(isAvailable);
        verify(bookMapper).selectById(1L);
    }

    @Test
    @DisplayName("检查图书是否可借 - 状态异常")
    void testIsBookAvailable_StatusNotNormal() {
        // Given
        testBook.setStatus(BookStatus.DISABLED);
        when(bookMapper.selectById(1L)).thenReturn(testBook);

        // When
        boolean isAvailable = bookService.isBookAvailable(1L);

        // Then
        assertFalse(isAvailable);
        verify(bookMapper).selectById(1L);
    }

    @Test
    @DisplayName("检查图书是否可借 - 库存为0")
    void testIsBookAvailable_NoStock() {
        // Given
        testBook.setAvailableQuantity(0);
        when(bookMapper.selectById(1L)).thenReturn(testBook);

        // When
        boolean isAvailable = bookService.isBookAvailable(1L);

        // Then
        assertFalse(isAvailable);
        verify(bookMapper).selectById(1L);
    }

    @Test
    @DisplayName("获取图书统计信息")
    void testGetBookStatistics() {
        // When
        BookStatistics statistics = bookService.getBookStatistics();

        // Then
        assertNotNull(statistics);
        assertTrue(statistics.getTotalBooks() >= 0);
        assertTrue(statistics.getAvailableBooks() >= 0);
        assertTrue(statistics.getBorrowedBooks() >= 0);
        assertNotNull(statistics.getCategoryStatistics());
    }
}
