package com.library.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.library.dto.ReservationRequest;
import com.library.entity.ReservationRecord;

import java.util.List;
import java.util.Map;

/**
 * 预约服务接口
 * 
 * @author Library Management System
 * @since 2025-01-19
 */
public interface ReservationService extends IService<ReservationRecord> {

    /**
     * 预约图书
     */
    ReservationRecord reserveBook(ReservationRequest request);

    /**
     * 取消预约
     */
    boolean cancelReservation(Long reservationId);

    /**
     * 履行预约（转为借阅）
     */
    boolean fulfillReservation(Long reservationId);

    /**
     * 分页查询预约记录
     */
    IPage<ReservationRecord> getReservationPage(Page<ReservationRecord> page,
                                               String keyword,
                                               Long userId,
                                               Long bookId,
                                               String status,
                                               Boolean expired);

    /**
     * 获取用户当前有效预约
     */
    List<ReservationRecord> getActiveReservationsByUserId(Long userId);

    /**
     * 获取图书的预约队列
     */
    List<ReservationRecord> getReservationQueueByBookId(Long bookId);

    /**
     * 检查用户是否可以预约图书
     */
    boolean canReserveBook(Long userId, Long bookId);

    /**
     * 获取用户当前预约数量
     */
    int getCurrentReservationCount(Long userId);

    /**
     * 获取用户在预约队列中的位置
     */
    int getUserReservationPosition(Long userId, Long bookId);

    /**
     * 获取过期的预约记录
     */
    List<ReservationRecord> getExpiredReservations();

    /**
     * 获取即将到期的预约记录
     */
    List<ReservationRecord> getExpiringSoonReservations(Integer hours);

    /**
     * 更新过期状态
     */
    void updateExpiredStatus();

    /**
     * 批量取消预约
     */
    boolean batchCancelReservations(List<Long> reservationIds);

    /**
     * 获取预约统计信息
     */
    Map<String, Object> getReservationStatistics();

    /**
     * 按日期获取预约统计
     */
    List<Map<String, Object>> getReservationStatisticsByDate(String startDate, String endDate);

    /**
     * 获取热门预约图书
     */
    List<Map<String, Object>> getTopReservedBooks(Integer limit);

    /**
     * 发送到期提醒
     */
    void sendExpirationReminders();

    /**
     * 发送可借阅通知
     */
    void sendAvailableNotifications(Long bookId);

    /**
     * 自动处理可借阅的预约
     */
    void autoProcessAvailableReservations();

    /**
     * 获取图书下一个预约者
     */
    ReservationRecord getNextReservation(Long bookId);

    /**
     * 检查预约规则
     */
    Map<String, Object> checkReservationRules(Long userId, Long bookId);
}
