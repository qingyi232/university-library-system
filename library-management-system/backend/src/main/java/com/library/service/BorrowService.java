package com.library.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.library.dto.*;
import com.library.entity.BorrowRecord;

import java.util.List;
import java.util.Map;

/**
 * 借阅服务接口
 * 
 * @author Library Management System
 * @since 2025-01-19
 */
public interface BorrowService extends IService<BorrowRecord> {

    /**
     * 借阅图书
     */
    List<BorrowRecord> borrowBooks(BorrowRequest request);

    /**
     * 归还图书
     */
    List<BorrowRecord> returnBooks(ReturnRequest request);

    /**
     * 续借图书
     */
    List<BorrowRecord> renewBooks(RenewRequest request);

    /**
     * 分页查询借阅记录
     */
    IPage<BorrowRecord> getBorrowPage(BorrowSearchRequest request);

    /**
     * 获取用户当前借阅的图书
     */
    List<BorrowRecord> getCurrentBorrowsByUserId(Long userId);

    /**
     * 获取用户借阅历史（已归还的记录）
     */
    List<BorrowRecord> getReturnedBorrowsByUserId(Long userId);

    /**
     * 获取逾期借阅记录
     */
    List<BorrowRecord> getOverdueRecords();

    /**
     * 获取即将到期的借阅记录
     */
    List<BorrowRecord> getDueSoonRecords(Integer days);

    /**
     * 检查用户是否可以借阅图书
     */
    boolean canBorrowBook(Long userId, Long bookId);

    /**
     * 检查用户是否可以续借
     */
    boolean canRenewBook(Long borrowRecordId);

    /**
     * 获取用户当前借阅数量
     */
    int getCurrentBorrowCount(Long userId);

    /**
     * 计算罚金
     */
    void calculateAndUpdateFine(Long borrowRecordId);

    /**
     * 批量计算罚金
     */
    void batchCalculateFines();

    /**
     * 更新逾期状态
     */
    void updateOverdueStatus();

    /**
     * 支付罚金
     */
    boolean payFine(Long borrowRecordId);

    /**
     * 获取借阅统计信息
     */
    Map<String, Object> getBorrowStatistics();

    /**
     * 按日期获取借阅统计
     */
    List<Map<String, Object>> getBorrowStatisticsByDate(String startDate, String endDate);

    /**
     * 按用户角色获取借阅统计
     */
    List<Map<String, Object>> getBorrowStatisticsByUserRole();

    /**
     * 获取热门借阅用户
     */
    List<Map<String, Object>> getTopBorrowUsers(Integer limit);

    /**
     * 获取用户借阅历史统计
     */
    Map<String, Object> getUserBorrowHistory(Long userId);

    /**
     * 发送到期提醒
     */
    void sendDueReminders();

    /**
     * 发送逾期通知
     */
    void sendOverdueNotifications();

    /**
     * 批量归还图书
     */
    List<BorrowRecord> batchReturnBooks(List<Long> borrowRecordIds, String notes);

    /**
     * 强制归还（管理员操作）
     */
    BorrowRecord forceReturn(Long borrowRecordId, String reason);

    /**
     * 报告图书丢失
     */
    BorrowRecord reportLost(Long borrowRecordId, String notes);

    /**
     * 获取图书借阅历史
     */
    List<BorrowRecord> getBookBorrowHistory(Long bookId);

    /**
     * 检查借阅规则
     */
    Map<String, Object> checkBorrowRules(Long userId, List<Long> bookIds);

    /**
     * 从预约转借阅
     */
    BorrowRecord borrowFromReservation(Long reservationId);

    /**
     * 获取今日借阅数量
     */
    long getTodayBorrowCount();

    /**
     * 获取待审批的借阅申请
     */
    List<BorrowRecord> getPendingBorrowRequests();

    /**
     * 审批借阅申请 - 同意
     */
    BorrowRecord approveBorrowRequest(Long borrowRecordId, String notes);

    /**
     * 审批借阅申请 - 拒绝
     */
    BorrowRecord rejectBorrowRequest(Long borrowRecordId, String reason);

    /**
     * 获取用户的待审批申请
     */
    List<BorrowRecord> getPendingRequestsByUserId(Long userId);
}
