package com.library.service.impl;

import com.library.dto.StatisticsDto.*;
import com.library.mapper.BookMapper;
import com.library.mapper.BorrowRecordMapper;
import com.library.mapper.UserMapper;
import com.library.mapper.BookCategoryMapper;
import com.library.service.StatisticsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;
import java.util.Random;

/**
 * 统计分析服务实现
 */
@Slf4j
@Service
public class StatisticsServiceImpl implements StatisticsService {

    @Autowired
    private BookMapper bookMapper;

    @Autowired
    private BorrowRecordMapper borrowRecordMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private BookCategoryMapper categoryMapper;

    @Override
    public CoreMetrics getCoreMetrics() {
        log.info("获取核心指标统计");
        
        CoreMetrics metrics = new CoreMetrics();
        
        // 从数据库获取真实数据
        try {
            // 1. 获取图书总数
            Long totalBooks = bookMapper.selectCount(null);
            metrics.setTotalBooks(totalBooks != null ? totalBooks : 0L);
            
            // 2. 获取本月新增图书数
            // TODO: 需要在BookMapper中添加查询本月新增的方法
            metrics.setBooksGrowth(0);  // 暂时设为0
            
            // 3. 获取用户总数
            Long totalUsers = userMapper.selectCount(null);
            metrics.setTotalUsers(totalUsers != null ? totalUsers : 0L);
            
            // 4. 获取本月新增用户数
            // TODO: 需要在UserMapper中添加查询本月新增的方法
            metrics.setUsersGrowth(0);  // 暂时设为0
            
            // 5. 获取总借阅次数
            Long totalBorrows = borrowRecordMapper.selectCount(null);
            metrics.setTotalBorrows(totalBorrows != null ? totalBorrows : 0L);
            
            // 6. 获取本月借阅增长
            // TODO: 需要在BorrowRecordMapper中添加查询本月新增的方法
            metrics.setBorrowsGrowth(0);  // 暂时设为0
            
            // 7. 获取当前借阅中的图书数量（状态为BORROWED）
            Long currentBorrows = borrowRecordMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<com.library.entity.BorrowRecord>()
                    .eq("status", "BORROWED")
                    .eq("deleted", 0)
            );
            metrics.setCurrentBorrows(currentBorrows != null ? currentBorrows : 0L);
            
            // 8. 获取待审批的借阅申请数量（状态为PENDING）
            Long pendingApprovals = borrowRecordMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<com.library.entity.BorrowRecord>()
                    .eq("status", "PENDING")
                    .eq("deleted", 0)
            );
            metrics.setPendingApprovals(pendingApprovals != null ? pendingApprovals : 0L);
            
            log.info("核心指标统计 - 图书总数: {}, 用户总数: {}, 总借阅: {}, 当前借阅: {}, 待审批: {}", 
                totalBooks, totalUsers, totalBorrows, currentBorrows, pendingApprovals);
            
        } catch (Exception e) {
            log.error("获取核心指标统计失败", e);
            // 出错时返回0值
            metrics.setTotalBooks(0L);
            metrics.setBooksGrowth(0);
            metrics.setTotalUsers(0L);
            metrics.setUsersGrowth(0);
            metrics.setTotalBorrows(0L);
            metrics.setBorrowsGrowth(0);
            metrics.setCurrentBorrows(0L);
            metrics.setPendingApprovals(0L);
        }
        
        return metrics;
    }

    @Override
    public List<TrendPoint> getTrendData(TrendRequest request) {
        log.info("获取趋势数据，周期: {}", request.getPeriod());
        
        List<TrendPoint> trendPoints = new ArrayList<>();
        
        // 根据周期确定天数
        int days = switch (request.getPeriod()) {
            case "week" -> 7;
            case "month" -> 30;
            case "quarter" -> 90;
            default -> 30;
        };
        
        LocalDate endDate = LocalDate.now();
        Random random = new Random();
        
        // 生成趋势数据点
        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = endDate.minusDays(i);
            TrendPoint point = new TrendPoint();
            point.setDate(date.format(DateTimeFormatter.ofPattern("MM-dd")));
            point.setBorrowCount(random.nextInt(50) + 20);
            point.setReturnCount(random.nextInt(40) + 15);
            trendPoints.add(point);
        }
        
        return trendPoints;
    }

    @Override
    public List<CategoryStats> getCategoryStats() {
        log.info("获取分类统计数据");
        
        List<CategoryStats> categoryStatsList = new ArrayList<>();
        
        // TODO: 实际实现时从数据库获取
        // 模拟数据
        String[] categories = {"计算机科学", "文学", "历史", "数学", "物理学", "其他"};
        int[] counts = {435, 321, 234, 198, 156, 179};
        int total = 1523;
        
        for (int i = 0; i < categories.length; i++) {
            CategoryStats stats = new CategoryStats();
            stats.setCategoryId((long) (i + 1));
            stats.setCategoryName(categories[i]);
            stats.setBookCount(counts[i]);
            stats.setBorrowCount(counts[i] * 2); // 假设每本书平均借阅2次
            stats.setPercentage((double) counts[i] / total * 100);
            categoryStatsList.add(stats);
        }
        
        return categoryStatsList;
    }

    @Override
    public List<PopularBook> getPopularBooks(RankingRequest request) {
        log.info("获取热门图书排行，限制数量: {}", request.getLimit());
        
        List<PopularBook> popularBooks = new ArrayList<>();
        
        // TODO: 实际实现时从数据库查询
        // 模拟热门图书数据
        String[][] bookData = {
            {"Java核心技术 卷I：基础知识", "Cay S. Horstmann", "9787111689637", "156"},
            {"算法导论", "Thomas H. Cormen", "9787111407010", "134"},
            {"数据结构与算法", "Mark Allen Weiss", "9787111213826", "123"},
            {"Spring Boot实战", "Craig Walls", "9787115404827", "98"},
            {"MySQL技术内幕", "Baron Schwartz", "9787121091094", "87"},
            {"深入理解Java虚拟机", "周志明", "9787111421900", "76"},
            {"Effective Java", "Joshua Bloch", "9787111255833", "65"},
            {"设计模式", "Gang of Four", "9787111075462", "54"}
        };
        
        int limit = request.getLimit() != null ? request.getLimit() : 10;
        limit = Math.min(limit, bookData.length);
        
        for (int i = 0; i < limit; i++) {
            PopularBook book = new PopularBook();
            book.setBookId((long) (i + 1));
            book.setTitle(bookData[i][0]);
            book.setAuthor(bookData[i][1]);
            book.setIsbn(bookData[i][2]);
            book.setBorrowCount(Integer.parseInt(bookData[i][3]));
            book.setRank(i + 1);
            popularBooks.add(book);
        }
        
        return popularBooks;
    }

    @Override
    public UserActivity getUserActivity() {
        log.info("获取用户活跃度统计");
        
        UserActivity activity = new UserActivity();
        
        try {
            // 获取总用户数
            Long totalUsers = userMapper.selectCount(null);
            
            // TODO: 活跃用户和新用户需要根据实际业务逻辑计算
            activity.setActiveUsers(totalUsers != null ? totalUsers.intValue() : 0);
            activity.setNewUsers(0);  // 暂时设为0
            activity.setFrequentUsers(0);  // 暂时设为0
            
            // 用户类型统计 - 从数据库获取真实数据
            List<UserTypeStats> userTypeStats = new ArrayList<>();
            
            // 统计各角色用户数量
            Long studentCount = userMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<com.library.entity.User>()
                    .eq("role", "STUDENT")
                    .eq("deleted", 0)
            );
            
            Long teacherCount = userMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<com.library.entity.User>()
                    .eq("role", "TEACHER")
                    .eq("deleted", 0)
            );
            
            Long adminCount = userMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<com.library.entity.User>()
                    .eq("role", "ADMIN")
                    .eq("deleted", 0)
            );
            
            Long librarianCount = userMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<com.library.entity.User>()
                    .eq("role", "LIBRARIAN")
                    .eq("deleted", 0)
            );
            
            int total = (studentCount != null ? studentCount.intValue() : 0) +
                       (teacherCount != null ? teacherCount.intValue() : 0) +
                       (adminCount != null ? adminCount.intValue() : 0) +
                       (librarianCount != null ? librarianCount.intValue() : 0);
            
            // 学生统计
            UserTypeStats students = new UserTypeStats();
            students.setUserType("STUDENT");
            students.setCount(studentCount != null ? studentCount.intValue() : 0);
            students.setPercentage(total > 0 ? (double) students.getCount() / total * 100 : 0.0);
            userTypeStats.add(students);
            
            // 教师统计
            UserTypeStats teachers = new UserTypeStats();
            teachers.setUserType("TEACHER");
            teachers.setCount(teacherCount != null ? teacherCount.intValue() : 0);
            teachers.setPercentage(total > 0 ? (double) teachers.getCount() / total * 100 : 0.0);
            userTypeStats.add(teachers);
            
            // 管理员统计
            UserTypeStats admins = new UserTypeStats();
            admins.setUserType("ADMIN");
            admins.setCount(adminCount != null ? adminCount.intValue() : 0);
            admins.setPercentage(total > 0 ? (double) admins.getCount() / total * 100 : 0.0);
            userTypeStats.add(admins);
            
            // 图书管理员统计
            if (librarianCount != null && librarianCount > 0) {
                UserTypeStats librarians = new UserTypeStats();
                librarians.setUserType("LIBRARIAN");
                librarians.setCount(librarianCount.intValue());
                librarians.setPercentage(total > 0 ? (double) librarians.getCount() / total * 100 : 0.0);
                userTypeStats.add(librarians);
            }
            
            activity.setUserTypeStats(userTypeStats);
            
            log.info("用户活跃度统计 - 学生: {}, 教师: {}, 管理员: {}, 图书管理员: {}", 
                studentCount, teacherCount, adminCount, librarianCount);
            
        } catch (Exception e) {
            log.error("获取用户活跃度统计失败", e);
            // 出错时返回空列表
            activity.setActiveUsers(0);
            activity.setNewUsers(0);
            activity.setFrequentUsers(0);
            activity.setUserTypeStats(new ArrayList<>());
        }
        
        return activity;
    }

    @Override
    public List<RecentActivity> getRecentActivities(Integer limit) {
        log.info("获取最近活动，限制数量: {}", limit);
        
        int actualLimit = limit != null ? limit : 10;
        List<RecentActivity> activities = new ArrayList<>();
        
        try {
            com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<com.library.entity.BorrowRecord> wrapper =
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
            wrapper.orderByDesc("updated_time").last("LIMIT " + actualLimit);
            
            List<com.library.entity.BorrowRecord> records = borrowRecordMapper.selectList(wrapper);
            
            for (com.library.entity.BorrowRecord record : records) {
                RecentActivity activity = new RecentActivity();
                activity.setId(record.getId());
                
                com.library.entity.User user = userMapper.selectById(record.getUserId());
                if (user != null) {
                    activity.setUserName(user.getUsername());
                    activity.setUserRealName(user.getRealName());
                } else {
                    activity.setUserName("未知用户");
                    activity.setUserRealName("未知用户");
                }
                
                com.library.entity.Book book = bookMapper.selectById(record.getBookId());
                activity.setBookTitle(book != null ? book.getTitle() : "未知图书");
                
                String status = record.getStatus() != null ? record.getStatus().name() : "";
                switch (status) {
                    case "BORROWED": activity.setAction("借阅了"); break;
                    case "RETURNED": activity.setAction("归还了"); break;
                    case "PENDING": activity.setAction("申请借阅"); break;
                    case "OVERDUE": activity.setAction("逾期未还"); activity.setImportant(true); break;
                    case "REJECTED": activity.setAction("被拒绝"); break;
                    default: activity.setAction("操作了"); break;
                }
                
                activity.setTime(record.getUpdatedTime() != null ? record.getUpdatedTime() : record.getCreatedTime());
                if (activity.getImportant() == null) activity.setImportant(false);
                
                activities.add(activity);
            }
        } catch (Exception e) {
            log.error("获取最近活动失败: {}", e.getMessage());
        }
        
        return activities;
    }

    @Override
    public OverviewResponse getOverview(DateRangeRequest request) {
        log.info("获取统计概览");
        
        OverviewResponse overview = new OverviewResponse();
        
        // 组装概览数据
        overview.setMetrics(getCoreMetrics());
        
        TrendRequest trendRequest = new TrendRequest();
        trendRequest.setPeriod("month");
        overview.setTrendData(getTrendData(trendRequest));
        
        overview.setCategoryStats(getCategoryStats());
        
        RankingRequest rankingRequest = new RankingRequest();
        rankingRequest.setLimit(5);
        overview.setPopularBooks(getPopularBooks(rankingRequest));
        
        overview.setUserActivity(getUserActivity());
        overview.setRecentActivities(getRecentActivities(10));
        
        return overview;
    }

    @Override
    public List<BorrowStats> getBorrowStats(DateRangeRequest request) {
        log.info("获取借阅统计数据");
        
        List<BorrowStats> borrowStatsList = new ArrayList<>();
        
        LocalDate startDate = request.getStartDate().toLocalDate();
        LocalDate endDate = request.getEndDate().toLocalDate();
        
        Random random = new Random();
        
        // 按日期生成借阅统计
        LocalDate currentDate = startDate;
        while (!currentDate.isAfter(endDate)) {
            BorrowStats stats = new BorrowStats();
            stats.setDate(currentDate.atStartOfDay());
            stats.setDailyBorrows(random.nextInt(50) + 10);
            stats.setDailyReturns(random.nextInt(45) + 8);
            stats.setOverdueBorrows(random.nextInt(5));
            stats.setAvgBorrowDays(15.0 + random.nextDouble() * 10);
            
            borrowStatsList.add(stats);
            currentDate = currentDate.plusDays(1);
        }
        
        return borrowStatsList;
    }

    @Override
    public List<BookStatDetail> getBookStatDetails(RankingRequest request) {
        log.info("获取图书统计详情");
        
        List<BookStatDetail> bookStats = new ArrayList<>();
        
        // TODO: 实际实现时从数据库查询
        // 模拟数据
        List<PopularBook> popularBooks = getPopularBooks(request);
        
        for (PopularBook popularBook : popularBooks) {
            BookStatDetail detail = new BookStatDetail();
            detail.setBookId(popularBook.getBookId());
            detail.setTitle(popularBook.getTitle());
            detail.setAuthor(popularBook.getAuthor());
            detail.setTotalBorrows(popularBook.getBorrowCount());
            detail.setCurrentBorrows(new Random().nextInt(5));
            detail.setAvgRating(3.5 + new Random().nextDouble() * 1.5);
            detail.setReviewCount(new Random().nextInt(20) + 5);
            detail.setLastBorrowTime(LocalDateTime.now().minusDays(new Random().nextInt(30)));
            
            bookStats.add(detail);
        }
        
        return bookStats;
    }

    @Override
    public List<UserBorrowStat> getUserBorrowStats(RankingRequest request) {
        log.info("获取用户借阅统计");
        
        List<UserBorrowStat> userStats = new ArrayList<>();
        
        // TODO: 实际实现时从数据库查询
        // 模拟用户借阅统计数据
        String[][] userData = {
            {"student01", "张三", "STUDENT", "45", "3", "2", "10.5"},
            {"teacher01", "李老师", "TEACHER", "67", "5", "1", "5.0"},
            {"student02", "王五", "STUDENT", "34", "2", "0", "0.0"},
            {"student03", "赵六", "STUDENT", "28", "1", "3", "15.0"},
            {"teacher02", "孙老师", "TEACHER", "52", "4", "0", "0.0"}
        };
        
        int limit = request.getLimit() != null ? request.getLimit() : 10;
        limit = Math.min(limit, userData.length);
        
        for (int i = 0; i < limit; i++) {
            UserBorrowStat stat = new UserBorrowStat();
            stat.setUserId((long) (i + 1));
            stat.setUserName(userData[i][0]);
            stat.setUserRealName(userData[i][1]);
            stat.setUserRole(userData[i][2]);
            stat.setTotalBorrows(Integer.parseInt(userData[i][3]));
            stat.setCurrentBorrows(Integer.parseInt(userData[i][4]));
            stat.setOverdueTimes(Integer.parseInt(userData[i][5]));
            stat.setTotalFine(Double.parseDouble(userData[i][6]));
            stat.setLastBorrowTime(LocalDateTime.now().minusDays(new Random().nextInt(30)));
            
            userStats.add(stat);
        }
        
        return userStats;
    }

    @Override
    public List<MonthlyReport> getMonthlyReport(Integer year) {
        log.info("获取月度报表，年份: {}", year);
        
        List<MonthlyReport> monthlyReports = new ArrayList<>();
        
        Random random = new Random();
        
        for (int month = 1; month <= 12; month++) {
            MonthlyReport report = new MonthlyReport();
            report.setMonth(String.format("%d-%02d", year, month));
            report.setNewBooks(random.nextInt(50) + 10);
            report.setNewUsers(random.nextInt(100) + 20);
            report.setTotalBorrows(random.nextInt(500) + 200);
            report.setTotalReturns(random.nextInt(480) + 180);
            report.setOverdueBorrows(random.nextInt(20) + 5);
            report.setFineAmount(random.nextDouble() * 200 + 50);
            report.setUtilizationRate(0.6 + random.nextDouble() * 0.3);
            
            monthlyReports.add(report);
        }
        
        return monthlyReports;
    }

    @Override
    public byte[] exportReport(ExportRequest request) {
        log.info("导出统计报告，类型: {}, 格式: {}", request.getReportType(), request.getFormat());
        
        // TODO: 实际实现时生成Excel或PDF报告
        // 这里返回模拟数据
        String reportContent = "统计报告内容示例\n报告类型: " + request.getReportType() + "\n";
        return reportContent.getBytes();
    }

    @Override
    public CoreMetrics getRealTimeMetrics() {
        log.info("获取实时统计数据");
        return getCoreMetrics();
    }

    @Override
    public List<CategoryStats> getBookUtilizationStats() {
        log.info("获取图书利用率统计");
        
        List<CategoryStats> categoryStats = getCategoryStats();
        
        // 计算利用率（借阅次数/图书数量）
        Random random = new Random();
        for (CategoryStats stats : categoryStats) {
            double utilizationRate = 0.6 + random.nextDouble() * 0.4; // 60%-100%
            stats.setPercentage(utilizationRate * 100);
        }
        
        return categoryStats;
    }

    @Override
    public List<BorrowStats> getOverdueStats() {
        log.info("获取逾期统计");
        
        DateRangeRequest request = new DateRangeRequest();
        request.setStartDate(LocalDateTime.now().minusDays(30));
        request.setEndDate(LocalDateTime.now());
        
        List<BorrowStats> borrowStats = getBorrowStats(request);
        
        // 只返回逾期相关数据
        return borrowStats.stream()
                .filter(stats -> stats.getOverdueBorrows() > 0)
                .collect(Collectors.toList());
    }

    @Override
    public List<BorrowStats> getFineStats(DateRangeRequest request) {
        log.info("获取罚金统计");
        
        List<BorrowStats> fineStats = new ArrayList<>();
        
        LocalDate startDate = request.getStartDate().toLocalDate();
        LocalDate endDate = request.getEndDate().toLocalDate();
        
        Random random = new Random();
        
        LocalDate currentDate = startDate;
        while (!currentDate.isAfter(endDate)) {
            BorrowStats stats = new BorrowStats();
            stats.setDate(currentDate.atStartOfDay());
            // 这里可以扩展stats类添加罚金字段，目前用overdueBorrows表示罚金产生数量
            stats.setOverdueBorrows(random.nextInt(10));
            stats.setAvgBorrowDays(random.nextDouble() * 50 + 5); // 这里表示平均罚金金额
            
            fineStats.add(stats);
            currentDate = currentDate.plusDays(1);
        }
        
        return fineStats;
    }
}
