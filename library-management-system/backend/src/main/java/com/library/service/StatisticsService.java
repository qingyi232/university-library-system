package com.library.service;

import com.library.dto.StatisticsDto.*;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 统计分析服务接口
 */
public interface StatisticsService {

    /**
     * 获取核心指标统计
     */
    CoreMetrics getCoreMetrics();

    /**
     * 获取趋势数据
     */
    List<TrendPoint> getTrendData(TrendRequest request);

    /**
     * 获取分类统计
     */
    List<CategoryStats> getCategoryStats();

    /**
     * 获取热门图书排行
     */
    List<PopularBook> getPopularBooks(RankingRequest request);

    /**
     * 获取用户活跃度统计
     */
    UserActivity getUserActivity();

    /**
     * 获取最近活动
     */
    List<RecentActivity> getRecentActivities(Integer limit);

    /**
     * 获取统计概览
     */
    OverviewResponse getOverview(DateRangeRequest request);

    /**
     * 获取借阅统计
     */
    List<BorrowStats> getBorrowStats(DateRangeRequest request);

    /**
     * 获取图书统计详情
     */
    List<BookStatDetail> getBookStatDetails(RankingRequest request);

    /**
     * 获取用户借阅统计
     */
    List<UserBorrowStat> getUserBorrowStats(RankingRequest request);

    /**
     * 获取月度报表
     */
    List<MonthlyReport> getMonthlyReport(Integer year);

    /**
     * 导出统计报告
     */
    byte[] exportReport(ExportRequest request);

    /**
     * 获取实时统计数据
     */
    CoreMetrics getRealTimeMetrics();

    /**
     * 获取图书利用率统计
     */
    List<CategoryStats> getBookUtilizationStats();

    /**
     * 获取逾期统计
     */
    List<BorrowStats> getOverdueStats();

    /**
     * 获取罚金统计
     */
    List<BorrowStats> getFineStats(DateRangeRequest request);
}
