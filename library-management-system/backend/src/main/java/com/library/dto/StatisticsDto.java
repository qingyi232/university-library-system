package com.library.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 统计分析相关DTO
 */
public class StatisticsDto {

    /**
     * 核心指标统计
     */
    @Data
    public static class CoreMetrics {
        private Long totalBooks;          // 图书总数
        private Integer booksGrowth;      // 图书增长数
        private Long totalUsers;          // 用户总数  
        private Integer usersGrowth;      // 用户增长数
        private Long totalBorrows;        // 总借阅量
        private Integer borrowsGrowth;    // 借阅增长数
        private Long currentBorrows;      // 当前在借
        private Long pendingApprovals;    // 待审批数
    }

    /**
     * 趋势数据点
     */
    @Data
    public static class TrendPoint {
        private String date;              // 日期
        private Integer borrowCount;      // 借阅数量
        private Integer returnCount;      // 归还数量
    }

    /**
     * 趋势数据请求
     */
    @Data
    public static class TrendRequest {
        private String period;            // 时间周期：week/month/quarter
        private LocalDateTime startDate; // 开始日期
        private LocalDateTime endDate;    // 结束日期
    }

    /**
     * 分类统计
     */
    @Data
    public static class CategoryStats {
        private Long categoryId;          // 分类ID
        private String categoryName;      // 分类名称
        private Integer bookCount;        // 图书数量
        private Integer borrowCount;      // 借阅次数
        private Double percentage;        // 占比
    }

    /**
     * 热门图书
     */
    @Data
    public static class PopularBook {
        private Long bookId;              // 图书ID
        private String title;             // 图书标题
        private String author;            // 作者
        private String isbn;              // ISBN
        private Integer borrowCount;      // 借阅次数
        private Integer rank;             // 排名
    }

    /**
     * 用户活跃度统计
     */
    @Data
    public static class UserActivity {
        private Integer activeUsers;      // 活跃用户数
        private Integer newUsers;         // 新用户数
        private Integer frequentUsers;    // 高频用户数
        private List<UserTypeStats> userTypeStats; // 用户类型统计
    }

    /**
     * 用户类型统计
     */
    @Data
    public static class UserTypeStats {
        private String userType;          // 用户类型
        private Integer count;            // 数量
        private Double percentage;        // 占比
    }

    /**
     * 借阅统计
     */
    @Data
    public static class BorrowStats {
        private LocalDateTime date;       // 日期
        private Integer dailyBorrows;     // 日借阅量
        private Integer dailyReturns;     // 日归还量
        private Integer overdueBorrows;   // 逾期借阅
        private Double avgBorrowDays;     // 平均借阅天数
    }

    /**
     * 时间范围请求
     */
    @Data
    public static class DateRangeRequest {
        private LocalDateTime startDate;  // 开始时间
        private LocalDateTime endDate;    // 结束时间
        private String granularity;       // 时间粒度：day/week/month
    }

    /**
     * 排行榜请求
     */
    @Data
    public static class RankingRequest {
        private String type;              // 排行类型：books/users/categories
        private Integer limit;            // 返回数量限制
        private LocalDateTime startDate; // 统计开始时间
        private LocalDateTime endDate;    // 统计结束时间
    }

    /**
     * 导出统计请求
     */
    @Data
    public static class ExportRequest {
        private String reportType;        // 报告类型：daily/weekly/monthly
        private LocalDateTime startDate; // 开始时间
        private LocalDateTime endDate;    // 结束时间
        private List<String> metrics;     // 包含的指标
        private String format;            // 导出格式：excel/pdf
    }

    /**
     * 实时活动
     */
    @Data
    public static class RecentActivity {
        private Long id;                  // 活动ID
        private String userName;          // 用户名
        private String userRealName;      // 用户真实姓名
        private String action;            // 动作：borrow/return/renew/reserve
        private String bookTitle;         // 图书标题
        private LocalDateTime time;       // 时间
        private String extra;             // 额外信息
        private Boolean important;        // 是否重要
    }

    /**
     * 统计概览响应
     */
    @Data
    public static class OverviewResponse {
        private CoreMetrics metrics;              // 核心指标
        private List<TrendPoint> trendData;       // 趋势数据
        private List<CategoryStats> categoryStats; // 分类统计
        private List<PopularBook> popularBooks;   // 热门图书
        private UserActivity userActivity;        // 用户活跃度
        private List<RecentActivity> recentActivities; // 最近活动
    }

    /**
     * 图书统计详情
     */
    @Data
    public static class BookStatDetail {
        private Long bookId;              // 图书ID
        private String title;             // 标题
        private String author;            // 作者
        private Integer totalBorrows;     // 总借阅次数
        private Integer currentBorrows;   // 当前借阅数
        private Double avgRating;         // 平均评分
        private Integer reviewCount;      // 评论数量
        private LocalDateTime lastBorrowTime; // 最后借阅时间
    }

    /**
     * 用户借阅统计
     */
    @Data
    public static class UserBorrowStat {
        private Long userId;              // 用户ID
        private String userName;          // 用户名
        private String userRealName;      // 真实姓名
        private String userRole;          // 用户角色
        private Integer totalBorrows;     // 总借阅次数
        private Integer currentBorrows;   // 当前借阅数
        private Integer overdueTimes;     // 逾期次数
        private Double totalFine;         // 总罚金
        private LocalDateTime lastBorrowTime; // 最后借阅时间
    }

    /**
     * 月度报表
     */
    @Data
    public static class MonthlyReport {
        private String month;             // 月份
        private Integer newBooks;         // 新增图书
        private Integer newUsers;         // 新增用户
        private Integer totalBorrows;     // 总借阅量
        private Integer totalReturns;     // 总归还量
        private Integer overdueBorrows;   // 逾期借阅
        private Double fineAmount;        // 罚金金额
        private Double utilizationRate;   // 图书利用率
    }
}
