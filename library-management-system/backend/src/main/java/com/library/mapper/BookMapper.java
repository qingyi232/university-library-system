package com.library.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.library.entity.Book;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

/**
 * 图书数据访问层
 * 
 * @author Library Management System
 * @since 2025-01-17
 */
@Mapper
public interface BookMapper extends BaseMapper<Book> {

    /**
     * 分页查询图书列表
     */
    @Select("<script>" +
            "SELECT b.*, bc.name as category_name " +
            "FROM book b " +
            "LEFT JOIN book_category bc ON b.category_id = bc.id " +
            "WHERE b.deleted = 0 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND (b.title LIKE CONCAT('%', #{keyword}, '%') " +
            "OR b.author LIKE CONCAT('%', #{keyword}, '%') " +
            "OR b.isbn LIKE CONCAT('%', #{keyword}, '%') " +
            "OR b.publisher LIKE CONCAT('%', #{keyword}, '%') " +
            "OR b.call_number LIKE CONCAT('%', #{keyword}, '%')) " +
            "</if>" +
            "<if test='categoryId != null'>" +
            "AND b.category_id = #{categoryId} " +
            "</if>" +
            "<if test='status != null'>" +
            "AND b.status = #{status} " +
            "</if>" +
            "<if test='location != null and location != \"\"'>" +
            "AND b.location LIKE CONCAT('%', #{location}, '%') " +
            "</if>" +
            "<if test='availableOnly != null and availableOnly == true'>" +
            "AND b.available_quantity > 0 AND b.status = 1 " +
            "</if>" +
            "ORDER BY b.updated_time DESC" +
            "</script>")
    IPage<Book> selectBookPage(Page<Book> page,
                              @Param("keyword") String keyword,
                              @Param("categoryId") Long categoryId,
                              @Param("status") Integer status,
                              @Param("location") String location,
                              @Param("availableOnly") Boolean availableOnly);

    /**
     * 根据ISBN查找图书
     */
    @Select("SELECT * FROM book WHERE isbn = #{isbn} AND deleted = 0")
    Book findByIsbn(@Param("isbn") String isbn);

    /**
     * 根据索书号查找图书
     */
    @Select("SELECT * FROM book WHERE call_number = #{callNumber} AND deleted = 0")
    Book findByCallNumber(@Param("callNumber") String callNumber);

    /**
     * 获取热门图书列表
     */
    @Select("SELECT b.*, bc.name as category_name, " +
            "COALESCE(br.borrow_count, 0) as borrow_count " +
            "FROM book b " +
            "LEFT JOIN book_category bc ON b.category_id = bc.id " +
            "LEFT JOIN (" +
            "    SELECT book_id, COUNT(*) as borrow_count " +
            "    FROM borrow_record " +
            "    WHERE deleted = 0 " +
            "    GROUP BY book_id" +
            ") br ON b.id = br.book_id " +
            "WHERE b.deleted = 0 AND b.status = 1 " +
            "ORDER BY borrow_count DESC, b.updated_time DESC " +
            "LIMIT #{limit}")
    List<Book> getPopularBooks(@Param("limit") Integer limit);

    /**
     * 获取新书推荐
     */
    @Select("SELECT b.*, bc.name as category_name " +
            "FROM book b " +
            "LEFT JOIN book_category bc ON b.category_id = bc.id " +
            "WHERE b.deleted = 0 AND b.status = 1 " +
            "ORDER BY b.created_time DESC " +
            "LIMIT #{limit}")
    List<Book> getNewBooks(@Param("limit") Integer limit);

    /**
     * 统计图书数量
     */
    @Select("SELECT " +
            "COUNT(*) as total, " +
            "SUM(CASE WHEN status = 1 THEN 1 ELSE 0 END) as normal, " +
            "SUM(CASE WHEN available_quantity > 0 THEN 1 ELSE 0 END) as available, " +
            "SUM(CASE WHEN available_quantity = 0 THEN 1 ELSE 0 END) as unavailable " +
            "FROM book WHERE deleted = 0")
    Map<String, Object> getBookStatistics();

    /**
     * 按分类统计图书数量
     */
    @Select("SELECT bc.name, COUNT(b.id) as count " +
            "FROM book_category bc " +
            "LEFT JOIN book b ON bc.id = b.category_id AND b.deleted = 0 " +
            "WHERE bc.deleted = 0 " +
            "GROUP BY bc.id, bc.name " +
            "ORDER BY count DESC")
    List<Map<String, Object>> countBooksByCategory();

    /**
     * 更新图书数量
     */
    @Update("UPDATE book SET " +
            "available_quantity = available_quantity + #{availableDelta}, " +
            "borrowed_quantity = borrowed_quantity + #{borrowedDelta} " +
            "WHERE id = #{bookId}")
    int updateBookQuantity(@Param("bookId") Long bookId,
                          @Param("availableDelta") Integer availableDelta,
                          @Param("borrowedDelta") Integer borrowedDelta);

    /**
     * 全文搜索图书
     */
    @Select("<script>" +
            "SELECT b.*, bc.name as category_name " +
            "FROM book b " +
            "LEFT JOIN book_category bc ON b.category_id = bc.id " +
            "WHERE b.deleted = 0 AND b.status = 1 " +
            "AND (b.title LIKE CONCAT('%', #{keyword}, '%') " +
            "OR b.author LIKE CONCAT('%', #{keyword}, '%') " +
            "OR b.isbn LIKE CONCAT('%', #{keyword}, '%') " +
            "OR b.publisher LIKE CONCAT('%', #{keyword}, '%') " +
            "OR b.keywords LIKE CONCAT('%', #{keyword}, '%')) " +
            "ORDER BY b.updated_time DESC " +
            "LIMIT #{limit}" +
            "</script>")
    List<Book> fullTextSearch(@Param("keyword") String keyword, @Param("limit") Integer limit);

    /**
     * 批量更新图书状态
     */
    @Update("<script>" +
            "UPDATE book SET status = #{status} WHERE id IN " +
            "<foreach collection='bookIds' item='id' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach>" +
            "</script>")
    int batchUpdateStatus(@Param("bookIds") List<Long> bookIds, @Param("status") Integer status);
}
