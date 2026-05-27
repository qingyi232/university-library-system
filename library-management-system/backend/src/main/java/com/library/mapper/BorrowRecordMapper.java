package com.library.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.library.entity.BorrowRecord;
import org.apache.ibatis.annotations.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 借阅记录数据访问层
 * 
 * @author Library Management System
 * @since 2025-01-19
 */
@Mapper
public interface BorrowRecordMapper extends BaseMapper<BorrowRecord> {

    /**
     * 分页查询借阅记录
     */
    @Select("<script>" +
            "SELECT br.*, u.username, u.real_name as user_real_name, " +
            "b.title as book_title, b.author as book_author, b.isbn as book_isbn " +
            "FROM borrow_record br " +
            "LEFT JOIN sys_user u ON br.user_id = u.id " +
            "LEFT JOIN book b ON br.book_id = b.id " +
            "WHERE br.deleted = 0 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND (u.username LIKE CONCAT('%', #{keyword}, '%') " +
            "OR u.real_name LIKE CONCAT('%', #{keyword}, '%') " +
            "OR b.title LIKE CONCAT('%', #{keyword}, '%') " +
            "OR b.author LIKE CONCAT('%', #{keyword}, '%') " +
            "OR b.isbn LIKE CONCAT('%', #{keyword}, '%')) " +
            "</if>" +
            "<if test='userId != null'>" +
            "AND br.user_id = #{userId} " +
            "</if>" +
            "<if test='bookId != null'>" +
            "AND br.book_id = #{bookId} " +
            "</if>" +
            "<if test='status != null and status != \"\"'>" +
            "AND br.status = #{status} " +
            "</if>" +
            "<if test='userName != null and userName != \"\"'>" +
            "AND u.username LIKE CONCAT('%', #{userName}, '%') " +
            "</if>" +
            "<if test='bookTitle != null and bookTitle != \"\"'>" +
            "AND b.title LIKE CONCAT('%', #{bookTitle}, '%') " +
            "</if>" +
            "<if test='borrowStartDate != null'>" +
            "AND br.borrow_date >= #{borrowStartDate} " +
            "</if>" +
            "<if test='borrowEndDate != null'>" +
            "AND br.borrow_date &lt;= #{borrowEndDate} " +
            "</if>" +
            "<if test='dueStartDate != null'>" +
            "AND br.due_date >= #{dueStartDate} " +
            "</if>" +
            "<if test='dueEndDate != null'>" +
            "AND br.due_date &lt;= #{dueEndDate} " +
            "</if>" +
            "<if test='overdue != null and overdue == true'>" +
            "AND br.status = 'BORROWED' AND br.due_date &lt; NOW() " +
            "</if>" +
            "<if test='hasFine != null and hasFine == true'>" +
            "AND br.fine_amount > 0 " +
            "</if>" +
            "<if test='finePaid != null'>" +
            "AND br.fine_paid = #{finePaid} " +
            "</if>" +
            "ORDER BY " +
            "<choose>" +
            "<when test='sortField == \"borrow_date\"'>br.borrow_date</when>" +
            "<when test='sortField == \"due_date\"'>br.due_date</when>" +
            "<when test='sortField == \"return_date\"'>br.return_date</when>" +
            "<when test='sortField == \"user_name\"'>u.real_name</when>" +
            "<when test='sortField == \"book_title\"'>b.title</when>" +
            "<otherwise>br.borrow_date</otherwise>" +
            "</choose>" +
            "<choose>" +
            "<when test='sortOrder == \"asc\"'>ASC</when>" +
            "<otherwise>DESC</otherwise>" +
            "</choose>" +
            "</script>")
    IPage<BorrowRecord> selectBorrowPage(Page<BorrowRecord> page,
                                        @Param("keyword") String keyword,
                                        @Param("userId") Long userId,
                                        @Param("bookId") Long bookId,
                                        @Param("status") String status,
                                        @Param("userName") String userName,
                                        @Param("bookTitle") String bookTitle,
                                        @Param("borrowStartDate") LocalDateTime borrowStartDate,
                                        @Param("borrowEndDate") LocalDateTime borrowEndDate,
                                        @Param("dueStartDate") LocalDateTime dueStartDate,
                                        @Param("dueEndDate") LocalDateTime dueEndDate,
                                        @Param("overdue") Boolean overdue,
                                        @Param("hasFine") Boolean hasFine,
                                        @Param("finePaid") Boolean finePaid,
                                        @Param("sortField") String sortField,
                                        @Param("sortOrder") String sortOrder);

    /**
     * 获取用户当前借阅的图书
     */
    @Select("SELECT br.*, b.title as book_title, b.author as book_author, b.isbn as book_isbn " +
            "FROM borrow_record br " +
            "LEFT JOIN book b ON br.book_id = b.id " +
            "WHERE br.user_id = #{userId} AND br.status = 'BORROWED' AND br.deleted = 0 " +
            "ORDER BY br.borrow_date DESC")
    List<BorrowRecord> selectCurrentBorrowsByUserId(@Param("userId") Long userId);

    /**
     * 获取逾期借阅记录
     */
    @Select("SELECT br.*, u.username, u.real_name as user_real_name, " +
            "b.title as book_title, b.author as book_author, b.isbn as book_isbn " +
            "FROM borrow_record br " +
            "LEFT JOIN sys_user u ON br.user_id = u.id " +
            "LEFT JOIN book b ON br.book_id = b.id " +
            "WHERE br.status = 'BORROWED' AND br.due_date < NOW() AND br.deleted = 0 " +
            "ORDER BY br.due_date ASC")
    List<BorrowRecord> selectOverdueRecords();

    /**
     * 获取即将到期的借阅记录
     */
    @Select("SELECT br.*, u.username, u.real_name as user_real_name, " +
            "b.title as book_title, b.author as book_author, b.isbn as book_isbn " +
            "FROM borrow_record br " +
            "LEFT JOIN sys_user u ON br.user_id = u.id " +
            "LEFT JOIN book b ON br.book_id = b.id " +
            "WHERE br.status = 'BORROWED' " +
            "AND br.due_date BETWEEN NOW() AND DATE_ADD(NOW(), INTERVAL #{days} DAY) " +
            "AND br.deleted = 0 " +
            "ORDER BY br.due_date ASC")
    List<BorrowRecord> selectDueSoonRecords(@Param("days") Integer days);

    /**
     * 统计用户当前借阅数量
     */
    @Select("SELECT COUNT(*) FROM borrow_record " +
            "WHERE user_id = #{userId} AND status = 'BORROWED' AND deleted = 0")
    int countCurrentBorrowsByUserId(@Param("userId") Long userId);

    /**
     * 检查用户是否已借阅某本图书
     */
    @Select("SELECT COUNT(*) FROM borrow_record " +
            "WHERE user_id = #{userId} AND book_id = #{bookId} AND status = 'BORROWED' AND deleted = 0")
    int countUserBookBorrow(@Param("userId") Long userId, @Param("bookId") Long bookId);

    /**
     * 获取借阅统计信息
     */
    @Select("SELECT " +
            "COUNT(*) as total_borrows, " +
            "SUM(CASE WHEN status = 'BORROWED' THEN 1 ELSE 0 END) as current_borrows, " +
            "SUM(CASE WHEN status = 'RETURNED' THEN 1 ELSE 0 END) as returned_borrows, " +
            "SUM(CASE WHEN status = 'OVERDUE' THEN 1 ELSE 0 END) as overdue_borrows, " +
            "SUM(CASE WHEN status = 'LOST' THEN 1 ELSE 0 END) as lost_borrows, " +
            "SUM(fine_amount) as total_fine, " +
            "SUM(CASE WHEN fine_paid = 1 THEN fine_amount ELSE 0 END) as paid_fine " +
            "FROM borrow_record WHERE deleted = 0")
    Map<String, Object> getBorrowStatistics();

    /**
     * 按日期统计借阅数量
     */
    @Select("SELECT DATE(borrow_date) as date, COUNT(*) as count " +
            "FROM borrow_record " +
            "WHERE borrow_date >= #{startDate} AND borrow_date <= #{endDate} AND deleted = 0 " +
            "GROUP BY DATE(borrow_date) " +
            "ORDER BY date")
    List<Map<String, Object>> getBorrowStatisticsByDate(@Param("startDate") LocalDateTime startDate,
                                                        @Param("endDate") LocalDateTime endDate);

    /**
     * 按用户角色统计借阅数量
     */
    @Select("SELECT u.role, COUNT(br.id) as count " +
            "FROM borrow_record br " +
            "LEFT JOIN sys_user u ON br.user_id = u.id " +
            "WHERE br.deleted = 0 " +
            "GROUP BY u.role " +
            "ORDER BY count DESC")
    List<Map<String, Object>> getBorrowStatisticsByUserRole();

    /**
     * 获取热门借阅用户
     */
    @Select("SELECT u.id, u.username, u.real_name, COUNT(br.id) as borrow_count " +
            "FROM borrow_record br " +
            "LEFT JOIN sys_user u ON br.user_id = u.id " +
            "WHERE br.deleted = 0 " +
            "GROUP BY u.id, u.username, u.real_name " +
            "ORDER BY borrow_count DESC " +
            "LIMIT #{limit}")
    List<Map<String, Object>> getTopBorrowUsers(@Param("limit") Integer limit);

    /**
     * 更新借阅记录状态
     */
    @Update("UPDATE borrow_record SET status = #{status}, updated_time = NOW() " +
            "WHERE id = #{id}")
    int updateBorrowStatus(@Param("id") Long id, @Param("status") String status);

    /**
     * 批量更新逾期状态
     */
    @Update("UPDATE borrow_record SET status = 'OVERDUE', updated_time = NOW() " +
            "WHERE status = 'BORROWED' AND due_date < NOW() AND deleted = 0")
    int batchUpdateOverdueStatus();

    /**
     * 计算罚金
     */
    @Update("UPDATE borrow_record SET fine_amount = #{fineAmount}, updated_time = NOW() " +
            "WHERE id = #{id}")
    int updateFineAmount(@Param("id") Long id, @Param("fineAmount") BigDecimal fineAmount);

    /**
     * 更新罚金支付状态
     */
    @Update("UPDATE borrow_record SET fine_paid = #{finePaid}, updated_time = NOW() " +
            "WHERE id = #{id}")
    int updateFinePaidStatus(@Param("id") Long id, @Param("finePaid") Boolean finePaid);

    /**
     * 获取用户借阅历史统计
     */
    @Select("SELECT " +
            "COUNT(*) as total_count, " +
            "SUM(CASE WHEN status = 'RETURNED' THEN 1 ELSE 0 END) as returned_count, " +
            "AVG(DATEDIFF(COALESCE(return_date, NOW()), borrow_date)) as avg_borrow_days, " +
            "SUM(fine_amount) as total_fine " +
            "FROM borrow_record " +
            "WHERE user_id = #{userId} AND deleted = 0")
    Map<String, Object> getUserBorrowHistory(@Param("userId") Long userId);
}
