package com.library.controller;

import com.library.dto.ApiResponse;
import com.library.dto.StatisticsDto.*;
import com.library.service.StatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 统计分析控制器
 */
@Slf4j
@Tag(name = "统计分析", description = "统计分析相关API")
@RestController
@RequestMapping("/statistics")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    @Operation(summary = "获取核心指标统计")
    @GetMapping("/metrics")
    public ApiResponse<CoreMetrics> getCoreMetrics() {
        log.info("获取核心指标统计");
        CoreMetrics metrics = statisticsService.getCoreMetrics();
        return ApiResponse.success(metrics);
    }

    @Operation(summary = "获取趋势数据")
    @PostMapping("/trend")
    public ApiResponse<List<TrendPoint>> getTrendData(@Valid @RequestBody TrendRequest request) {
        log.info("获取趋势数据，周期: {}", request.getPeriod());
        List<TrendPoint> trendData = statisticsService.getTrendData(request);
        return ApiResponse.success(trendData);
    }

    @Operation(summary = "获取分类统计")
    @GetMapping("/categories")
    public ApiResponse<List<CategoryStats>> getCategoryStats() {
        log.info("获取分类统计");
        List<CategoryStats> categoryStats = statisticsService.getCategoryStats();
        return ApiResponse.success(categoryStats);
    }

    @Operation(summary = "获取热门图书排行")
    @PostMapping("/popular-books")
    public ApiResponse<List<PopularBook>> getPopularBooks(@Valid @RequestBody RankingRequest request) {
        log.info("获取热门图书排行");
        List<PopularBook> popularBooks = statisticsService.getPopularBooks(request);
        return ApiResponse.success(popularBooks);
    }

    @Operation(summary = "获取用户活跃度统计")
    @GetMapping("/user-activity")
    public ApiResponse<UserActivity> getUserActivity() {
        log.info("获取用户活跃度统计");
        UserActivity userActivity = statisticsService.getUserActivity();
        return ApiResponse.success(userActivity);
    }

    @Operation(summary = "获取最近活动")
    @GetMapping("/recent-activities")
    public ApiResponse<List<RecentActivity>> getRecentActivities(
            @Parameter(description = "返回数量限制") @RequestParam(defaultValue = "10") Integer limit) {
        log.info("获取最近活动，限制: {}", limit);
        List<RecentActivity> activities = statisticsService.getRecentActivities(limit);
        return ApiResponse.success(activities);
    }

    @Operation(summary = "获取统计概览")
    @PostMapping("/overview")
    public ApiResponse<OverviewResponse> getOverview(@Valid @RequestBody DateRangeRequest request) {
        log.info("获取统计概览");
        OverviewResponse overview = statisticsService.getOverview(request);
        return ApiResponse.success(overview);
    }

    @Operation(summary = "获取借阅统计")
    @PostMapping("/borrows")
    public ApiResponse<List<BorrowStats>> getBorrowStats(@Valid @RequestBody DateRangeRequest request) {
        log.info("获取借阅统计");
        List<BorrowStats> borrowStats = statisticsService.getBorrowStats(request);
        return ApiResponse.success(borrowStats);
    }

    @Operation(summary = "获取图书统计详情")
    @PostMapping("/books/details")
    public ApiResponse<List<BookStatDetail>> getBookStatDetails(@Valid @RequestBody RankingRequest request) {
        log.info("获取图书统计详情");
        List<BookStatDetail> bookStats = statisticsService.getBookStatDetails(request);
        return ApiResponse.success(bookStats);
    }

    @Operation(summary = "获取用户借阅统计")
    @PostMapping("/users/borrows")
    public ApiResponse<List<UserBorrowStat>> getUserBorrowStats(@Valid @RequestBody RankingRequest request) {
        log.info("获取用户借阅统计");
        List<UserBorrowStat> userStats = statisticsService.getUserBorrowStats(request);
        return ApiResponse.success(userStats);
    }

    @Operation(summary = "获取月度报表")
    @GetMapping("/monthly-report/{year}")
    public ApiResponse<List<MonthlyReport>> getMonthlyReport(
            @Parameter(description = "年份") @PathVariable Integer year) {
        log.info("获取月度报表，年份: {}", year);
        List<MonthlyReport> monthlyReport = statisticsService.getMonthlyReport(year);
        return ApiResponse.success(monthlyReport);
    }

    @Operation(summary = "导出统计报告")
    @PostMapping("/export")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<byte[]> exportReport(@Valid @RequestBody ExportRequest request) {
        log.info("导出统计报告，类型: {}", request.getReportType());
        
        byte[] reportData = statisticsService.exportReport(request);
        
        String filename = "statistics_report_" + System.currentTimeMillis();
        String contentType = "excel".equals(request.getFormat()) ? 
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet" :
                "application/pdf";
        String extension = "excel".equals(request.getFormat()) ? ".xlsx" : ".pdf";
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(contentType));
        headers.setContentDispositionFormData("attachment", filename + extension);
        headers.setContentLength(reportData.length);
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(reportData);
    }

    @Operation(summary = "获取实时统计数据")
    @GetMapping("/realtime")
    public ApiResponse<CoreMetrics> getRealTimeMetrics() {
        log.info("获取实时统计数据");
        CoreMetrics metrics = statisticsService.getRealTimeMetrics();
        return ApiResponse.success(metrics);
    }

    @Operation(summary = "获取图书利用率统计")
    @GetMapping("/book-utilization")
    public ApiResponse<List<CategoryStats>> getBookUtilizationStats() {
        log.info("获取图书利用率统计");
        List<CategoryStats> utilizationStats = statisticsService.getBookUtilizationStats();
        return ApiResponse.success(utilizationStats);
    }

    @Operation(summary = "获取逾期统计")
    @GetMapping("/overdue")
    public ApiResponse<List<BorrowStats>> getOverdueStats() {
        log.info("获取逾期统计");
        List<BorrowStats> overdueStats = statisticsService.getOverdueStats();
        return ApiResponse.success(overdueStats);
    }

    @Operation(summary = "获取罚金统计")
    @PostMapping("/fines")
    public ApiResponse<List<BorrowStats>> getFineStats(@Valid @RequestBody DateRangeRequest request) {
        log.info("获取罚金统计");
        List<BorrowStats> fineStats = statisticsService.getFineStats(request);
        return ApiResponse.success(fineStats);
    }

    @Operation(summary = "获取当前时间段概览（快捷接口）")
    @GetMapping("/dashboard")
    public ApiResponse<OverviewResponse> getDashboardData() {
        log.info("获取仪表板数据");
        
        DateRangeRequest request = new DateRangeRequest();
        request.setStartDate(LocalDateTime.now().minusDays(30));
        request.setEndDate(LocalDateTime.now());
        
        OverviewResponse overview = statisticsService.getOverview(request);
        return ApiResponse.success(overview);
    }
}
