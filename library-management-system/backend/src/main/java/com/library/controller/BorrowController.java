package com.library.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.library.dto.*;
import com.library.entity.BorrowRecord;
import com.library.service.BorrowService;
import com.library.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 借阅管理控制器
 * 
 * @author Library Management System
 * @since 2025-01-19
 */
@Slf4j
@RestController
@RequestMapping("/borrow")
@RequiredArgsConstructor
@Validated
public class BorrowController {

    private final BorrowService borrowService;

    /**
     * 借阅图书
     */
    @PostMapping("/borrow")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN') or (hasRole('TEACHER') or hasRole('STUDENT'))")
    public ApiResponse<List<BorrowRecord>> borrowBooks(@Valid @RequestBody BorrowRequest request) {
        try {
            List<BorrowRecord> records = borrowService.borrowBooks(request);
            log.info("借阅图书成功: userId={}, bookIds={}", request.getUserId(), request.getBookIds());
            return ApiResponse.success(records, "借阅成功");
        } catch (Exception e) {
            log.error("借阅图书失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 归还图书
     */
    @PostMapping("/return")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN') or (hasRole('TEACHER') or hasRole('STUDENT'))")
    public ApiResponse<List<BorrowRecord>> returnBooks(@Valid @RequestBody ReturnRequest request) {
        try {
            List<BorrowRecord> records = borrowService.returnBooks(request);
            log.info("归还图书成功: borrowRecordIds={}", request.getBorrowRecordIds());
            return ApiResponse.success(records, "归还成功");
        } catch (Exception e) {
            log.error("归还图书失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 续借图书
     */
    @PostMapping("/renew")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN') or (hasRole('TEACHER') or hasRole('STUDENT'))")
    public ApiResponse<List<BorrowRecord>> renewBooks(@Valid @RequestBody RenewRequest request) {
        try {
            List<BorrowRecord> records = borrowService.renewBooks(request);
            log.info("续借图书成功: borrowRecordIds={}", request.getBorrowRecordIds());
            return ApiResponse.success(records, "续借成功");
        } catch (Exception e) {
            log.error("续借图书失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 分页查询借阅记录
     */
    @GetMapping("/records")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN') or hasRole('TEACHER') or hasRole('STUDENT')")
    public ApiResponse<IPage<BorrowRecord>> getBorrowPage(@ModelAttribute BorrowSearchRequest request) {
        try {
            IPage<BorrowRecord> result = borrowService.getBorrowPage(request);
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("查询借阅记录失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 获取用户当前借阅记录
     */
    @GetMapping("/current/{userId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN') or #userId == authentication.principal")
    public ApiResponse<List<BorrowRecord>> getCurrentBorrows(@PathVariable @NotNull Long userId) {
        try {
            List<BorrowRecord> records = borrowService.getCurrentBorrowsByUserId(userId);
            return ApiResponse.success(records);
        } catch (Exception e) {
            log.error("获取用户当前借阅记录失败: userId={}, error={}", userId, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 获取当前用户的借阅记录
     */
    @GetMapping("/my-borrowed")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN') or hasRole('TEACHER') or hasRole('STUDENT')")
    public ApiResponse<List<BorrowRecord>> getMyBorrowedBooks() {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            log.info("=== 获取我的借阅记录 ===");
            log.info("当前用户ID: {}", userId);
            
            if (userId == null) {
                // 暂时返回空列表，实际应该返回错误
                log.warn("无法获取当前用户ID");
                return ApiResponse.success(new ArrayList<>());
            }
            List<BorrowRecord> records = borrowService.getCurrentBorrowsByUserId(userId);
            log.info("查询到借阅记录数量: {}", records.size());
            return ApiResponse.success(records);
        } catch (Exception e) {
            log.error("获取我的借阅记录失败: {}", e.getMessage(), e);
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 获取当前用户的借阅历史
     */
    @GetMapping("/my-history")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN') or hasRole('TEACHER') or hasRole('STUDENT')")
    public ApiResponse<List<BorrowRecord>> getMyBorrowHistory() {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            if (userId == null) {
                // 暂时返回空列表，实际应该返回错误
                log.warn("无法获取当前用户ID");
                return ApiResponse.success(new ArrayList<>());
            }
            List<BorrowRecord> records = borrowService.getReturnedBorrowsByUserId(userId);
            return ApiResponse.success(records);
        } catch (Exception e) {
            log.error("获取我的借阅历史失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 获取逾期借阅记录
     */
    @GetMapping("/overdue")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN') or hasRole('TEACHER') or hasRole('STUDENT')")
    public ApiResponse<List<BorrowRecord>> getOverdueRecords() {
        try {
            List<BorrowRecord> records = borrowService.getOverdueRecords();
            return ApiResponse.success(records);
        } catch (Exception e) {
            log.error("获取逾期借阅记录失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 获取即将到期的借阅记录
     */
    @GetMapping("/due-soon")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public ApiResponse<List<BorrowRecord>> getDueSoonRecords(@RequestParam(defaultValue = "3") Integer days) {
        try {
            List<BorrowRecord> records = borrowService.getDueSoonRecords(days);
            return ApiResponse.success(records);
        } catch (Exception e) {
            log.error("获取即将到期借阅记录失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 检查用户是否可以借阅图书
     */
    @GetMapping("/can-borrow")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN') or hasRole('TEACHER') or hasRole('STUDENT')")
    public ApiResponse<Boolean> canBorrowBook(@RequestParam Long userId, @RequestParam Long bookId) {
        try {
            boolean canBorrow = borrowService.canBorrowBook(userId, bookId);
            return ApiResponse.success(canBorrow);
        } catch (Exception e) {
            log.error("检查借阅权限失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 检查借阅规则
     */
    @PostMapping("/check-rules")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN') or hasRole('TEACHER') or hasRole('STUDENT')")
    public ApiResponse<Map<String, Object>> checkBorrowRules(@RequestBody Map<String, Object> request) {
        try {
            Long userId = Long.valueOf(request.get("userId").toString());
            @SuppressWarnings("unchecked")
            List<Long> bookIds = (List<Long>) request.get("bookIds");
            
            Map<String, Object> result = borrowService.checkBorrowRules(userId, bookIds);
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("检查借阅规则失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 支付罚金
     */
    @PostMapping("/{id}/pay-fine")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public ApiResponse<Void> payFine(@PathVariable @NotNull Long id) {
        try {
            boolean success = borrowService.payFine(id);
            if (success) {
                log.info("支付罚金成功: borrowRecordId={}", id);
                return ApiResponse.success("支付罚金成功");
            } else {
                return ApiResponse.error("支付罚金失败");
            }
        } catch (Exception e) {
            log.error("支付罚金失败: borrowRecordId={}, error={}", id, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 强制归还
     */
    @PostMapping("/{id}/force-return")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public ApiResponse<BorrowRecord> forceReturn(@PathVariable @NotNull Long id, 
                                                @RequestBody Map<String, String> request) {
        try {
            String reason = request.get("reason");
            if (reason == null || reason.trim().isEmpty()) {
                return ApiResponse.paramError("强制归还原因不能为空");
            }
            
            BorrowRecord record = borrowService.forceReturn(id, reason);
            log.info("强制归还成功: borrowRecordId={}", id);
            return ApiResponse.success(record, "强制归还成功");
        } catch (Exception e) {
            log.error("强制归还失败: borrowRecordId={}, error={}", id, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 报告图书丢失
     */
    @PostMapping("/{id}/report-lost")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public ApiResponse<BorrowRecord> reportLost(@PathVariable @NotNull Long id, 
                                               @RequestBody Map<String, String> request) {
        try {
            String notes = request.get("notes");
            BorrowRecord record = borrowService.reportLost(id, notes);
            log.info("报告图书丢失成功: borrowRecordId={}", id);
            return ApiResponse.success(record, "报告丢失成功");
        } catch (Exception e) {
            log.error("报告图书丢失失败: borrowRecordId={}, error={}", id, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 获取借阅统计信息
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public ApiResponse<Map<String, Object>> getBorrowStatistics() {
        try {
            Map<String, Object> statistics = borrowService.getBorrowStatistics();
            return ApiResponse.success(statistics);
        } catch (Exception e) {
            log.error("获取借阅统计失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 按日期获取借阅统计
     */
    @GetMapping("/statistics/by-date")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public ApiResponse<List<Map<String, Object>>> getBorrowStatisticsByDate(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        try {
            List<Map<String, Object>> statistics = borrowService.getBorrowStatisticsByDate(startDate, endDate);
            return ApiResponse.success(statistics);
        } catch (Exception e) {
            log.error("获取借阅日期统计失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 按用户角色获取借阅统计
     */
    @GetMapping("/statistics/by-role")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public ApiResponse<List<Map<String, Object>>> getBorrowStatisticsByUserRole() {
        try {
            List<Map<String, Object>> statistics = borrowService.getBorrowStatisticsByUserRole();
            return ApiResponse.success(statistics);
        } catch (Exception e) {
            log.error("获取借阅角色统计失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 获取热门借阅用户
     */
    @GetMapping("/top-users")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public ApiResponse<List<Map<String, Object>>> getTopBorrowUsers(@RequestParam(defaultValue = "10") Integer limit) {
        try {
            List<Map<String, Object>> users = borrowService.getTopBorrowUsers(limit);
            return ApiResponse.success(users);
        } catch (Exception e) {
            log.error("获取热门借阅用户失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/stats/user/{userId}")
    public ApiResponse<Map<String, Object>> getUserBorrowStats(@PathVariable @NotNull Long userId) {
        try {
            Map<String, Object> stats = new java.util.HashMap<>();
            List<BorrowRecord> current = borrowService.getCurrentBorrowsByUserId(userId);
            stats.put("currentBorrows", current != null ? current.size() : 0);
            stats.put("borrowLimit", 30);
            Map<String, Object> history = borrowService.getUserBorrowHistory(userId);
            stats.put("totalBorrowed", history != null ? history.getOrDefault("totalBorrowed", 0) : 0);
            stats.put("pendingReservations", 0);
            stats.put("overdueSoon", 0);
            return ApiResponse.success(stats);
        } catch (Exception e) {
            log.error("获取用户借阅统计失败: userId={}, error={}", userId, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 获取用户借阅历史统计
     */
    @GetMapping("/user-history/{userId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN') or #userId == authentication.principal")
    public ApiResponse<Map<String, Object>> getUserBorrowHistory(@PathVariable @NotNull Long userId) {
        try {
            Map<String, Object> history = borrowService.getUserBorrowHistory(userId);
            return ApiResponse.success(history);
        } catch (Exception e) {
            log.error("获取用户借阅历史失败: userId={}, error={}", userId, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 获取图书借阅历史
     */
    @GetMapping("/book-history/{bookId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public ApiResponse<List<BorrowRecord>> getBookBorrowHistory(@PathVariable @NotNull Long bookId) {
        try {
            List<BorrowRecord> history = borrowService.getBookBorrowHistory(bookId);
            return ApiResponse.success(history);
        } catch (Exception e) {
            log.error("获取图书借阅历史失败: bookId={}, error={}", bookId, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 获取待审批的借阅申请（管理员）
     */
    @GetMapping("/pending")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public ApiResponse<List<BorrowRecord>> getPendingBorrowRequests() {
        try {
            List<BorrowRecord> records = borrowService.getPendingBorrowRequests();
            log.info("获取待审批借阅申请，数量: {}", records.size());
            return ApiResponse.success(records);
        } catch (Exception e) {
            log.error("获取待审批借阅申请失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 审批借阅申请 - 同意
     */
    @PostMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public ApiResponse<BorrowRecord> approveBorrowRequest(
            @PathVariable @NotNull Long id,
            @RequestBody(required = false) Map<String, String> request) {
        try {
            String notes = request != null ? request.get("notes") : null;
            BorrowRecord record = borrowService.approveBorrowRequest(id, notes);
            log.info("借阅申请审批通过: borrowRecordId={}", id);
            return ApiResponse.success(record, "审批通过，借阅成功");
        } catch (Exception e) {
            log.error("审批借阅申请失败: borrowRecordId={}, error={}", id, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 审批借阅申请 - 拒绝
     */
    @PostMapping("/{id}/reject")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public ApiResponse<BorrowRecord> rejectBorrowRequest(
            @PathVariable @NotNull Long id,
            @RequestBody Map<String, String> request) {
        try {
            String reason = request.get("reason");
            if (reason == null || reason.trim().isEmpty()) {
                return ApiResponse.paramError("拒绝原因不能为空");
            }
            BorrowRecord record = borrowService.rejectBorrowRequest(id, reason);
            log.info("借阅申请已拒绝: borrowRecordId={}", id);
            return ApiResponse.success(record, "已拒绝该借阅申请");
        } catch (Exception e) {
            log.error("拒绝借阅申请失败: borrowRecordId={}, error={}", id, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 获取当前用户的待审批申请
     */
    @GetMapping("/my-pending")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN') or hasRole('TEACHER') or hasRole('STUDENT')")
    public ApiResponse<List<BorrowRecord>> getMyPendingRequests() {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            log.info("=== 获取我的待审批申请 ===");
            log.info("当前用户ID: {}", userId);
            
            if (userId == null) {
                log.warn("无法获取当前用户ID");
                return ApiResponse.success(new ArrayList<>());
            }
            List<BorrowRecord> records = borrowService.getPendingRequestsByUserId(userId);
            log.info("查询到待审批申请数量: {}", records.size());
            return ApiResponse.success(records);
        } catch (Exception e) {
            log.error("获取我的待审批申请失败: {}", e.getMessage(), e);
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 批量归还图书
     */
    @PostMapping("/batch-return")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    public ApiResponse<List<BorrowRecord>> batchReturnBooks(@RequestBody Map<String, Object> request) {
        try {
            @SuppressWarnings("unchecked")
            List<Long> borrowRecordIds = (List<Long>) request.get("borrowRecordIds");
            String notes = (String) request.get("notes");
            
            if (borrowRecordIds == null || borrowRecordIds.isEmpty()) {
                return ApiResponse.paramError("借阅记录ID列表不能为空");
            }
            
            List<BorrowRecord> records = borrowService.batchReturnBooks(borrowRecordIds, notes);
            log.info("批量归还图书成功: borrowRecordIds={}", borrowRecordIds);
            return ApiResponse.success(records, "批量归还成功");
        } catch (Exception e) {
            log.error("批量归还图书失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }
}
