package com.library.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.library.dto.ReservationRequest;
import com.library.entity.Book;
import com.library.entity.ReservationRecord;
import com.library.entity.User;
import com.library.mapper.ReservationRecordMapper;
import com.library.service.BookService;
import com.library.service.ReservationService;
import com.library.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 预约服务实现类
 * 
 * @author Library Management System
 * @since 2025-01-19
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReservationServiceImpl extends ServiceImpl<ReservationRecordMapper, ReservationRecord> implements ReservationService {

    private final ReservationRecordMapper reservationMapper;
    private final BookService bookService;
    private final UserService userService;

    @Value("${system.reservation.expire-days:3}")
    private Integer reservationExpireDays;

    @Value("${system.reservation.max-reservations:3}")
    private Integer maxReservations;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ReservationRecord reserveBook(ReservationRequest request) {
        // 验证用户
        User user = userService.getById(request.getUserId());
        if (user == null || !user.isEnabled()) {
            throw new RuntimeException("用户不存在或已被禁用");
        }

        // 验证图书
        Book book = bookService.getById(request.getBookId());
        if (book == null) {
            throw new RuntimeException("图书不存在");
        }

        // 检查预约规则
        Map<String, Object> ruleCheck = checkReservationRules(request.getUserId(), request.getBookId());
        if (!(Boolean) ruleCheck.get("canReserve")) {
            throw new RuntimeException((String) ruleCheck.get("message"));
        }

        // 创建预约记录
        ReservationRecord reservation = new ReservationRecord();
        reservation.setUserId(request.getUserId());
        reservation.setBookId(request.getBookId());
        reservation.setReservationDate(LocalDateTime.now());
        
        // 设置到期时间
        int expireDays = request.getReservationDays() != null ? request.getReservationDays() : reservationExpireDays;
        reservation.setExpireDate(request.getExpireTime() != null ? 
                                 request.getExpireTime() : 
                                 LocalDateTime.now().plusDays(expireDays));
        
        reservation.setStatus(ReservationRecord.Status.ACTIVE);
        reservation.setNotes(request.getNotes());
        reservation.setCreatedTime(LocalDateTime.now());
        reservation.setUpdatedTime(LocalDateTime.now());

        if (save(reservation)) {
            // 更新图书预约数量
            bookService.updateBookQuantity(book.getId(), 0, 0);
            log.info("用户{}预约图书{}成功", request.getUserId(), request.getBookId());
            return reservation;
        } else {
            throw new RuntimeException("预约失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelReservation(Long reservationId) {
        ReservationRecord reservation = getById(reservationId);
        if (reservation == null) {
            throw new RuntimeException("预约记录不存在");
        }

        if (!reservation.canCancel()) {
            throw new RuntimeException("预约状态不允许取消");
        }

        reservation.setStatus(ReservationRecord.Status.CANCELLED);
        reservation.setUpdatedTime(LocalDateTime.now());

        if (updateById(reservation)) {
            log.info("取消预约成功: {}", reservationId);
            return true;
        }
        return false;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean fulfillReservation(Long reservationId) {
        ReservationRecord reservation = getById(reservationId);
        if (reservation == null) {
            throw new RuntimeException("预约记录不存在");
        }

        if (!reservation.canFulfill()) {
            throw new RuntimeException("预约状态不允许履行");
        }

        reservation.setStatus(ReservationRecord.Status.FULFILLED);
        reservation.setUpdatedTime(LocalDateTime.now());

        if (updateById(reservation)) {
            log.info("履行预约成功: {}", reservationId);
            return true;
        }
        return false;
    }

    @Override
    public IPage<ReservationRecord> getReservationPage(Page<ReservationRecord> page,
                                                      String keyword,
                                                      Long userId,
                                                      Long bookId,
                                                      String status,
                                                      Boolean expired) {
        return reservationMapper.selectReservationPage(page, keyword, userId, bookId, status, expired);
    }

    @Override
    public List<ReservationRecord> getActiveReservationsByUserId(Long userId) {
        return reservationMapper.selectActiveReservationsByUserId(userId);
    }

    @Override
    public List<ReservationRecord> getReservationQueueByBookId(Long bookId) {
        return reservationMapper.selectReservationQueueByBookId(bookId);
    }

    @Override
    public boolean canReserveBook(Long userId, Long bookId) {
        // 检查用户是否存在且启用
        User user = userService.getById(userId);
        if (user == null || !user.isEnabled()) {
            return false;
        }

        // 检查图书是否存在
        Book book = bookService.getById(bookId);
        if (book == null) {
            return false;
        }

        // 检查图书是否可预约
        if (!book.isAvailableForReservation()) {
            return false;
        }

        // 检查用户当前预约数量
        int currentReservationCount = getCurrentReservationCount(userId);
        if (currentReservationCount >= maxReservations) {
            return false;
        }

        // 检查是否已预约此书
        return reservationMapper.countUserBookReservation(userId, bookId) == 0;
    }

    @Override
    public int getCurrentReservationCount(Long userId) {
        return reservationMapper.countActiveReservationsByUserId(userId);
    }

    @Override
    public int getUserReservationPosition(Long userId, Long bookId) {
        return reservationMapper.getUserReservationPosition(userId, bookId);
    }

    @Override
    public List<ReservationRecord> getExpiredReservations() {
        return reservationMapper.selectExpiredReservations();
    }

    @Override
    public List<ReservationRecord> getExpiringSoonReservations(Integer hours) {
        if (hours == null || hours <= 0) {
            hours = 24; // 默认24小时内到期
        }
        return reservationMapper.selectExpiringSoonReservations(hours);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateExpiredStatus() {
        reservationMapper.batchUpdateExpiredStatus();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchCancelReservations(List<Long> reservationIds) {
        boolean success = true;
        for (Long id : reservationIds) {
            try {
                cancelReservation(id);
            } catch (Exception e) {
                log.error("取消预约失败: {}", id, e);
                success = false;
            }
        }
        return success;
    }

    @Override
    public Map<String, Object> getReservationStatistics() {
        return reservationMapper.getReservationStatistics();
    }

    @Override
    public List<Map<String, Object>> getReservationStatisticsByDate(String startDate, String endDate) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime start = LocalDateTime.parse(startDate + " 00:00:00", formatter);
        LocalDateTime end = LocalDateTime.parse(endDate + " 23:59:59", formatter);
        return reservationMapper.getReservationStatisticsByDate(start, end);
    }

    @Override
    public List<Map<String, Object>> getTopReservedBooks(Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 10;
        }
        return reservationMapper.getTopReservedBooks(limit);
    }

    @Override
    public void sendExpirationReminders() {
        List<ReservationRecord> expiringSoonReservations = getExpiringSoonReservations(24);
        // TODO: 实现发送到期提醒的逻辑
        log.info("发送预约到期提醒，共{}条记录", expiringSoonReservations.size());
    }

    @Override
    public void sendAvailableNotifications(Long bookId) {
        ReservationRecord nextReservation = getNextReservation(bookId);
        if (nextReservation != null) {
            // TODO: 实现发送图书可借阅通知的逻辑
            log.info("发送图书可借阅通知: bookId={}, userId={}", bookId, nextReservation.getUserId());
        }
    }

    @Override
    public void autoProcessAvailableReservations() {
        // TODO: 实现自动处理可借阅预约的逻辑
        log.info("自动处理可借阅预约");
    }

    @Override
    public ReservationRecord getNextReservation(Long bookId) {
        return reservationMapper.selectEarliestReservationByBookId(bookId);
    }

    @Override
    public Map<String, Object> checkReservationRules(Long userId, Long bookId) {
        Map<String, Object> result = new HashMap<>();
        
        User user = userService.getById(userId);
        if (user == null || !user.isEnabled()) {
            result.put("canReserve", false);
            result.put("message", "用户不存在或已被禁用");
            return result;
        }

        Book book = bookService.getById(bookId);
        if (book == null) {
            result.put("canReserve", false);
            result.put("message", "图书不存在");
            return result;
        }

        // 检查图书是否可预约
        if (!book.isAvailableForReservation()) {
            result.put("canReserve", false);
            result.put("message", "图书当前不可预约");
            return result;
        }

        // 检查用户当前预约数量
        int currentReservationCount = getCurrentReservationCount(userId);
        if (currentReservationCount >= maxReservations) {
            result.put("canReserve", false);
            result.put("message", "超出最大预约数量限制，当前已预约" + currentReservationCount + "本，最大允许" + maxReservations + "本");
            return result;
        }

        // 检查是否已预约此书
        if (reservationMapper.countUserBookReservation(userId, bookId) > 0) {
            result.put("canReserve", false);
            result.put("message", "您已预约此图书");
            return result;
        }

        result.put("canReserve", true);
        result.put("message", "可以预约");
        return result;
    }
}
