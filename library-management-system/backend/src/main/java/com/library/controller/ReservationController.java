package com.library.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.library.dto.ApiResponse;
import com.library.dto.ReservationRequest;
import com.library.entity.ReservationRecord;
import com.library.service.BorrowService;
import com.library.service.ReservationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * 预约管理控制器
 * 
 * @author Library Management System
 * @since 2025-01-19
 */
@Slf4j
@RestController
@RequestMapping("/reservations")
@RequiredArgsConstructor
@Validated
public class ReservationController {

    private final ReservationService reservationService;
    private final BorrowService borrowService;

    /**
     * 预约图书
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('TEACHER') or hasRole('STUDENT')")
    public ApiResponse<ReservationRecord> reserveBook(@Valid @RequestBody ReservationRequest request) {
        try {
            ReservationRecord record = reservationService.reserveBook(request);
            log.info("预约图书成功: userId={}, bookId={}", request.getUserId(), request.getBookId());
            return ApiResponse.success(record, "预约成功");
        } catch (Exception e) {
            log.error("预约图书失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 取消预约
     */
    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TEACHER') or hasRole('STUDENT')")
    public ApiResponse<Void> cancelReservation(@PathVariable @NotNull Long id) {
        try {
            boolean success = reservationService.cancelReservation(id);
            if (success) {
                log.info("取消预约成功: reservationId={}", id);
                return ApiResponse.success("取消预约成功");
            } else {
                return ApiResponse.error("取消预约失败");
            }
        } catch (Exception e) {
            log.error("取消预约失败: reservationId={}, error={}", id, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 履行预约（转为借阅）
     */
    @PostMapping("/{id}/fulfill")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public ApiResponse<Void> fulfillReservation(@PathVariable @NotNull Long id) {
        try {
            // 直接从预约转为借阅
            borrowService.borrowFromReservation(id);
            log.info("履行预约成功: reservationId={}", id);
            return ApiResponse.success("履行预约成功，已转为借阅");
        } catch (Exception e) {
            log.error("履行预约失败: reservationId={}, error={}", id, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 分页查询预约记录
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN') or hasRole('STUDENT') or hasRole('TEACHER')")
    public ApiResponse<IPage<ReservationRecord>> getReservationPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long bookId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Boolean expired) {
        try {
            Page<ReservationRecord> page = new Page<>(current, size);
            IPage<ReservationRecord> result = reservationService.getReservationPage(page, keyword, userId, bookId, status, expired);
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("查询预约记录失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 根据ID查询预约详情
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public ApiResponse<ReservationRecord> getReservationById(@PathVariable @NotNull Long id) {
        try {
            ReservationRecord record = reservationService.getById(id);
            if (record == null) {
                return ApiResponse.notFound("预约记录不存在");
            }
            return ApiResponse.success(record);
        } catch (Exception e) {
            log.error("查询预约详情失败: reservationId={}, error={}", id, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 获取用户当前有效预约
     */
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN') or #userId == authentication.principal.id")
    public ApiResponse<List<ReservationRecord>> getUserActiveReservations(@PathVariable @NotNull Long userId) {
        try {
            List<ReservationRecord> records = reservationService.getActiveReservationsByUserId(userId);
            return ApiResponse.success(records);
        } catch (Exception e) {
            log.error("获取用户预约记录失败: userId={}, error={}", userId, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 获取图书预约队列
     */
    @GetMapping("/book/{bookId}/queue")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public ApiResponse<List<ReservationRecord>> getBookReservationQueue(@PathVariable @NotNull Long bookId) {
        try {
            List<ReservationRecord> records = reservationService.getReservationQueueByBookId(bookId);
            return ApiResponse.success(records);
        } catch (Exception e) {
            log.error("获取图书预约队列失败: bookId={}, error={}", bookId, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 检查用户是否可以预约图书
     */
    @GetMapping("/can-reserve")
    public ApiResponse<Boolean> canReserveBook(@RequestParam Long userId, @RequestParam Long bookId) {
        try {
            boolean canReserve = reservationService.canReserveBook(userId, bookId);
            return ApiResponse.success(canReserve);
        } catch (Exception e) {
            log.error("检查预约权限失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 检查预约规则
     */
    @PostMapping("/check-rules")
    public ApiResponse<Map<String, Object>> checkReservationRules(@RequestBody Map<String, Object> request) {
        try {
            Long userId = Long.valueOf(request.get("userId").toString());
            Long bookId = Long.valueOf(request.get("bookId").toString());
            
            Map<String, Object> result = reservationService.checkReservationRules(userId, bookId);
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("检查预约规则失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 获取用户在预约队列中的位置
     */
    @GetMapping("/position")
    public ApiResponse<Integer> getUserReservationPosition(@RequestParam Long userId, @RequestParam Long bookId) {
        try {
            int position = reservationService.getUserReservationPosition(userId, bookId);
            return ApiResponse.success(position);
        } catch (Exception e) {
            log.error("获取预约位置失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 获取过期预约记录
     */
    @GetMapping("/expired")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public ApiResponse<List<ReservationRecord>> getExpiredReservations() {
        try {
            List<ReservationRecord> records = reservationService.getExpiredReservations();
            return ApiResponse.success(records);
        } catch (Exception e) {
            log.error("获取过期预约记录失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 获取即将到期的预约记录
     */
    @GetMapping("/expiring-soon")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public ApiResponse<List<ReservationRecord>> getExpiringSoonReservations(@RequestParam(defaultValue = "24") Integer hours) {
        try {
            List<ReservationRecord> records = reservationService.getExpiringSoonReservations(hours);
            return ApiResponse.success(records);
        } catch (Exception e) {
            log.error("获取即将到期预约记录失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 批量取消预约
     */
    @PostMapping("/batch-cancel")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public ApiResponse<Void> batchCancelReservations(@RequestBody List<Long> reservationIds) {
        try {
            if (reservationIds == null || reservationIds.isEmpty()) {
                return ApiResponse.paramError("预约记录ID列表不能为空");
            }
            
            boolean success = reservationService.batchCancelReservations(reservationIds);
            if (success) {
                log.info("批量取消预约成功: reservationIds={}", reservationIds);
                return ApiResponse.success("批量取消预约成功");
            } else {
                return ApiResponse.error("批量取消预约失败");
            }
        } catch (Exception e) {
            log.error("批量取消预约失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 获取预约统计信息
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public ApiResponse<Map<String, Object>> getReservationStatistics() {
        try {
            Map<String, Object> statistics = reservationService.getReservationStatistics();
            return ApiResponse.success(statistics);
        } catch (Exception e) {
            log.error("获取预约统计失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 按日期获取预约统计
     */
    @GetMapping("/statistics/by-date")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public ApiResponse<List<Map<String, Object>>> getReservationStatisticsByDate(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        try {
            List<Map<String, Object>> statistics = reservationService.getReservationStatisticsByDate(startDate, endDate);
            return ApiResponse.success(statistics);
        } catch (Exception e) {
            log.error("获取预约日期统计失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 获取热门预约图书
     */
    @GetMapping("/top-books")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public ApiResponse<List<Map<String, Object>>> getTopReservedBooks(@RequestParam(defaultValue = "10") Integer limit) {
        try {
            List<Map<String, Object>> books = reservationService.getTopReservedBooks(limit);
            return ApiResponse.success(books);
        } catch (Exception e) {
            log.error("获取热门预约图书失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }
}
