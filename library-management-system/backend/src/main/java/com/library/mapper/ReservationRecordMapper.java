package com.library.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.library.entity.ReservationRecord;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 预约记录数据访问层
 * 
 * @author Library Management System
 * @since 2025-01-19
 */
@Mapper
public interface ReservationRecordMapper extends BaseMapper<ReservationRecord> {

    /**
     * 分页查询预约记录
     */
    @Select("<script>" +
            "SELECT rr.*, u.username, u.real_name as user_real_name, " +
            "b.title as book_title, b.author as book_author, b.isbn as book_isbn " +
            "FROM reservation_record rr " +
            "LEFT JOIN sys_user u ON rr.user_id = u.id " +
            "LEFT JOIN book b ON rr.book_id = b.id " +
            "WHERE rr.deleted = 0 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND (u.username LIKE CONCAT('%', #{keyword}, '%') " +
            "OR u.real_name LIKE CONCAT('%', #{keyword}, '%') " +
            "OR b.title LIKE CONCAT('%', #{keyword}, '%') " +
            "OR b.author LIKE CONCAT('%', #{keyword}, '%') " +
            "OR b.isbn LIKE CONCAT('%', #{keyword}, '%')) " +
            "</if>" +
            "<if test='userId != null'>" +
            "AND rr.user_id = #{userId} " +
            "</if>" +
            "<if test='bookId != null'>" +
            "AND rr.book_id = #{bookId} " +
            "</if>" +
            "<if test='status != null and status != \"\"'>" +
            "AND rr.status = #{status} " +
            "</if>" +
            "<if test='expired != null and expired == true'>" +
            "AND rr.status = 'ACTIVE' AND rr.expire_date &lt; NOW() " +
            "</if>" +
            "ORDER BY rr.reservation_date DESC" +
            "</script>")
    IPage<ReservationRecord> selectReservationPage(Page<ReservationRecord> page,
                                                   @Param("keyword") String keyword,
                                                   @Param("userId") Long userId,
                                                   @Param("bookId") Long bookId,
                                                   @Param("status") String status,
                                                   @Param("expired") Boolean expired);

    /**
     * 获取用户当前有效预约
     */
    @Select("SELECT rr.*, b.title as book_title, b.author as book_author, b.isbn as book_isbn " +
            "FROM reservation_record rr " +
            "LEFT JOIN book b ON rr.book_id = b.id " +
            "WHERE rr.user_id = #{userId} AND rr.status = 'ACTIVE' AND rr.deleted = 0 " +
            "ORDER BY rr.reservation_date DESC")
    List<ReservationRecord> selectActiveReservationsByUserId(@Param("userId") Long userId);

    /**
     * 获取图书的预约队列
     */
    @Select("SELECT rr.*, u.username, u.real_name as user_real_name " +
            "FROM reservation_record rr " +
            "LEFT JOIN sys_user u ON rr.user_id = u.id " +
            "WHERE rr.book_id = #{bookId} AND rr.status = 'ACTIVE' AND rr.deleted = 0 " +
            "ORDER BY rr.reservation_date ASC")
    List<ReservationRecord> selectReservationQueueByBookId(@Param("bookId") Long bookId);

    /**
     * 获取过期的预约记录
     */
    @Select("SELECT rr.*, u.username, u.real_name as user_real_name, " +
            "b.title as book_title, b.author as book_author " +
            "FROM reservation_record rr " +
            "LEFT JOIN sys_user u ON rr.user_id = u.id " +
            "LEFT JOIN book b ON rr.book_id = b.id " +
            "WHERE rr.status = 'ACTIVE' AND rr.expire_date < NOW() AND rr.deleted = 0 " +
            "ORDER BY rr.expire_date ASC")
    List<ReservationRecord> selectExpiredReservations();

    /**
     * 获取即将到期的预约记录
     */
    @Select("SELECT rr.*, u.username, u.real_name as user_real_name, " +
            "b.title as book_title, b.author as book_author " +
            "FROM reservation_record rr " +
            "LEFT JOIN sys_user u ON rr.user_id = u.id " +
            "LEFT JOIN book b ON rr.book_id = b.id " +
            "WHERE rr.status = 'ACTIVE' " +
            "AND rr.expire_date BETWEEN NOW() AND DATE_ADD(NOW(), INTERVAL #{hours} HOUR) " +
            "AND rr.deleted = 0 " +
            "ORDER BY rr.expire_date ASC")
    List<ReservationRecord> selectExpiringSoonReservations(@Param("hours") Integer hours);

    /**
     * 统计用户当前预约数量
     */
    @Select("SELECT COUNT(*) FROM reservation_record " +
            "WHERE user_id = #{userId} AND status = 'ACTIVE' AND deleted = 0")
    int countActiveReservationsByUserId(@Param("userId") Long userId);

    /**
     * 检查用户是否已预约某本图书
     */
    @Select("SELECT COUNT(*) FROM reservation_record " +
            "WHERE user_id = #{userId} AND book_id = #{bookId} AND status = 'ACTIVE' AND deleted = 0")
    int countUserBookReservation(@Param("userId") Long userId, @Param("bookId") Long bookId);

    /**
     * 获取图书当前预约数量
     */
    @Select("SELECT COUNT(*) FROM reservation_record " +
            "WHERE book_id = #{bookId} AND status = 'ACTIVE' AND deleted = 0")
    int countActiveReservationsByBookId(@Param("bookId") Long bookId);

    /**
     * 获取预约统计信息
     */
    @Select("SELECT " +
            "COUNT(*) as total_reservations, " +
            "SUM(CASE WHEN status = 'ACTIVE' THEN 1 ELSE 0 END) as active_reservations, " +
            "SUM(CASE WHEN status = 'FULFILLED' THEN 1 ELSE 0 END) as fulfilled_reservations, " +
            "SUM(CASE WHEN status = 'CANCELLED' THEN 1 ELSE 0 END) as cancelled_reservations, " +
            "SUM(CASE WHEN status = 'EXPIRED' THEN 1 ELSE 0 END) as expired_reservations " +
            "FROM reservation_record WHERE deleted = 0")
    Map<String, Object> getReservationStatistics();

    /**
     * 按日期统计预约数量
     */
    @Select("SELECT DATE(reservation_date) as date, COUNT(*) as count " +
            "FROM reservation_record " +
            "WHERE reservation_date >= #{startDate} AND reservation_date <= #{endDate} AND deleted = 0 " +
            "GROUP BY DATE(reservation_date) " +
            "ORDER BY date")
    List<Map<String, Object>> getReservationStatisticsByDate(@Param("startDate") LocalDateTime startDate,
                                                             @Param("endDate") LocalDateTime endDate);

    /**
     * 获取热门预约图书
     */
    @Select("SELECT b.id, b.title, b.author, COUNT(rr.id) as reservation_count " +
            "FROM reservation_record rr " +
            "LEFT JOIN book b ON rr.book_id = b.id " +
            "WHERE rr.deleted = 0 " +
            "GROUP BY b.id, b.title, b.author " +
            "ORDER BY reservation_count DESC " +
            "LIMIT #{limit}")
    List<Map<String, Object>> getTopReservedBooks(@Param("limit") Integer limit);

    /**
     * 更新预约状态
     */
    @Update("UPDATE reservation_record SET status = #{status}, updated_time = NOW() " +
            "WHERE id = #{id}")
    int updateReservationStatus(@Param("id") Long id, @Param("status") String status);

    /**
     * 批量更新过期状态
     */
    @Update("UPDATE reservation_record SET status = 'EXPIRED', updated_time = NOW() " +
            "WHERE status = 'ACTIVE' AND expire_date < NOW() AND deleted = 0")
    int batchUpdateExpiredStatus();

    /**
     * 获取用户在图书预约队列中的位置
     */
    @Select("SELECT COUNT(*) + 1 as position " +
            "FROM reservation_record " +
            "WHERE book_id = #{bookId} AND status = 'ACTIVE' AND deleted = 0 " +
            "AND reservation_date < (" +
            "  SELECT reservation_date FROM reservation_record " +
            "  WHERE user_id = #{userId} AND book_id = #{bookId} AND status = 'ACTIVE' AND deleted = 0" +
            ")")
    int getUserReservationPosition(@Param("userId") Long userId, @Param("bookId") Long bookId);

    /**
     * 获取图书最早的有效预约
     */
    @Select("SELECT * FROM reservation_record " +
            "WHERE book_id = #{bookId} AND status = 'ACTIVE' AND deleted = 0 " +
            "ORDER BY reservation_date ASC " +
            "LIMIT 1")
    ReservationRecord selectEarliestReservationByBookId(@Param("bookId") Long bookId);
}
