package com.library.controller;

import com.library.dto.ApiResponse;
import com.library.dto.SystemDto.*;
import com.library.service.SystemService;
import com.baomidou.mybatisplus.core.metadata.IPage;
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
import java.util.List;
import java.util.Map;

/**
 * 系统管理控制器
 */
@Slf4j
@Tag(name = "系统管理", description = "系统管理相关API")
@RestController
@RequestMapping("/system")
public class SystemController {

    @Autowired
    private SystemService systemService;

    // ========== 系统配置管理 ==========

    @Operation(summary = "获取所有系统配置")
    @GetMapping("/configs")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<SystemConfig>> getAllConfigs() {
        log.info("获取所有系统配置");
        List<SystemConfig> configs = systemService.getAllConfigs();
        return ApiResponse.success(configs);
    }

    @Operation(summary = "根据类型获取配置")
    @GetMapping("/configs/{configType}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<SystemConfig>> getConfigsByType(
            @Parameter(description = "配置类型") @PathVariable String configType) {
        log.info("获取{}类型配置", configType);
        List<SystemConfig> configs = systemService.getConfigsByType(configType);
        return ApiResponse.success(configs);
    }

    @Operation(summary = "获取单个配置")
    @GetMapping("/config/{configKey}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<SystemConfig> getConfig(
            @Parameter(description = "配置键") @PathVariable String configKey) {
        log.info("获取配置: {}", configKey);
        SystemConfig config = systemService.getConfig(configKey);
        return ApiResponse.success(config);
    }

    @Operation(summary = "更新系统配置")
    @PutMapping("/config")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> updateConfig(@Valid @RequestBody ConfigUpdateRequest request) {
        log.info("更新配置: {}", request.getConfigKey());
        systemService.updateConfig(request);
        return ApiResponse.success();
    }

    @Operation(summary = "批量更新配置")
    @PutMapping("/configs/batch")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> batchUpdateConfigs(@Valid @RequestBody BatchConfigRequest request) {
        log.info("批量更新配置");
        systemService.batchUpdateConfigs(request);
        return ApiResponse.success();
    }

    @Operation(summary = "重置配置")
    @PostMapping("/config/{configKey}/reset")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> resetConfig(
            @Parameter(description = "配置键") @PathVariable String configKey) {
        log.info("重置配置: {}", configKey);
        systemService.resetConfig(configKey);
        return ApiResponse.success();
    }

    // ========== 系统日志管理 ==========

    @Operation(summary = "分页查询系统日志")
    @PostMapping("/logs")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<IPage<SystemLog>> getSystemLogs(@Valid @RequestBody LogSearchRequest request) {
        log.info("分页查询系统日志");
        IPage<SystemLog> logs = systemService.getSystemLogs(request);
        return ApiResponse.success(logs);
    }

    @Operation(summary = "清理过期日志")
    @DeleteMapping("/logs/cleanup/{days}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> cleanExpiredLogs(
            @Parameter(description = "保留天数") @PathVariable Integer days) {
        log.info("清理{}天前的日志", days);
        systemService.cleanExpiredLogs(days);
        return ApiResponse.success();
    }

    @Operation(summary = "导出日志")
    @PostMapping("/logs/export")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<byte[]> exportLogs(@Valid @RequestBody LogSearchRequest request) {
        log.info("导出系统日志");
        
        byte[] logData = systemService.exportLogs(request);
        
        String filename = "system_logs_" + System.currentTimeMillis() + ".xlsx";
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", filename);
        headers.setContentLength(logData.length);
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(logData);
    }

    // ========== 系统信息和监控 ==========

    @Operation(summary = "获取系统信息")
    @GetMapping("/info")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<SystemInfo> getSystemInfo() {
        log.info("获取系统信息");
        SystemInfo info = systemService.getSystemInfo();
        return ApiResponse.success(info);
    }

    @Operation(summary = "获取系统资源信息")
    @GetMapping("/resource")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<SystemResource> getSystemResource() {
        log.info("获取系统资源信息");
        SystemResource resource = systemService.getSystemResource();
        return ApiResponse.success(resource);
    }

    @Operation(summary = "获取监控数据")
    @GetMapping("/monitor/{hours}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<MonitorData>> getMonitorData(
            @Parameter(description = "时间范围（小时）") @PathVariable Integer hours) {
        log.info("获取{}小时的监控数据", hours);
        List<MonitorData> monitorData = systemService.getMonitorData(hours);
        return ApiResponse.success(monitorData);
    }

    @Operation(summary = "系统健康检查")
    @GetMapping("/health")
    public ApiResponse<HealthCheck> healthCheck() {
        log.info("系统健康检查");
        HealthCheck healthCheck = systemService.healthCheck();
        return ApiResponse.success(healthCheck);
    }

    @Operation(summary = "获取系统运行状态")
    @GetMapping("/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Map<String, Object>> getSystemStatus() {
        log.info("获取系统运行状态");
        Map<String, Object> status = systemService.getSystemStatus();
        return ApiResponse.success(status);
    }

    // ========== 数据备份管理 ==========

    @Operation(summary = "获取所有备份")
    @GetMapping("/backups")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<BackupInfo>> getAllBackups() {
        log.info("获取所有备份");
        List<BackupInfo> backups = systemService.getAllBackups();
        return ApiResponse.success(backups);
    }

    @Operation(summary = "创建数据库备份")
    @PostMapping("/backup")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Long> createBackup(@Valid @RequestBody BackupRequest request) {
        log.info("创建数据库备份: {}", request.getBackupName());
        Long backupId = systemService.createBackup(request);
        return ApiResponse.success(backupId);
    }

    @Operation(summary = "恢复数据库")
    @PostMapping("/restore")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> restoreDatabase(@Valid @RequestBody RestoreRequest request) {
        log.info("恢复数据库，备份ID: {}", request.getBackupId());
        systemService.restoreDatabase(request);
        return ApiResponse.success();
    }

    @Operation(summary = "删除备份")
    @DeleteMapping("/backup/{backupId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> deleteBackup(
            @Parameter(description = "备份ID") @PathVariable Long backupId) {
        log.info("删除备份: {}", backupId);
        systemService.deleteBackup(backupId);
        return ApiResponse.success();
    }

    @Operation(summary = "获取备份状态")
    @GetMapping("/backup/{backupId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<BackupInfo> getBackupStatus(
            @Parameter(description = "备份ID") @PathVariable Long backupId) {
        log.info("获取备份状态: {}", backupId);
        BackupInfo backup = systemService.getBackupStatus(backupId);
        return ApiResponse.success(backup);
    }

    // ========== 缓存管理 ==========

    @Operation(summary = "获取缓存信息")
    @GetMapping("/cache")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<CacheInfo>> getCacheInfo() {
        log.info("获取缓存信息");
        List<CacheInfo> cacheInfo = systemService.getCacheInfo();
        return ApiResponse.success(cacheInfo);
    }

    @Operation(summary = "缓存操作")
    @PostMapping("/cache/operate")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> operateCache(@Valid @RequestBody CacheOperationRequest request) {
        log.info("缓存操作: {}", request.getOperation());
        systemService.operateCache(request);
        return ApiResponse.success();
    }

    @Operation(summary = "清理所有缓存")
    @DeleteMapping("/cache/clear")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> clearAllCache() {
        log.info("清理所有缓存");
        systemService.clearAllCache();
        return ApiResponse.success();
    }

    // ========== 系统通知管理 ==========

    @Operation(summary = "获取系统通知")
    @GetMapping("/notifications")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<SystemNotification>> getSystemNotifications() {
        log.info("获取系统通知");
        List<SystemNotification> notifications = systemService.getSystemNotifications();
        return ApiResponse.success(notifications);
    }

    @Operation(summary = "发送系统通知")
    @PostMapping("/notification")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> sendNotification(@Valid @RequestBody NotificationRequest request) {
        log.info("发送系统通知: {}", request.getTitle());
        systemService.sendNotification(request);
        return ApiResponse.success();
    }

    @Operation(summary = "标记通知已读")
    @PutMapping("/notification/{notificationId}/read")
    public ApiResponse<Void> markNotificationRead(
            @Parameter(description = "通知ID") @PathVariable Long notificationId) {
        log.info("标记通知已读: {}", notificationId);
        systemService.markNotificationRead(notificationId);
        return ApiResponse.success();
    }

    @Operation(summary = "删除通知")
    @DeleteMapping("/notification/{notificationId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> deleteNotification(
            @Parameter(description = "通知ID") @PathVariable Long notificationId) {
        log.info("删除通知: {}", notificationId);
        systemService.deleteNotification(notificationId);
        return ApiResponse.success();
    }

    // ========== 定时任务管理 ==========

    @Operation(summary = "获取所有定时任务")
    @GetMapping("/tasks")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<ScheduleTask>> getAllTasks() {
        log.info("获取所有定时任务");
        List<ScheduleTask> tasks = systemService.getAllTasks();
        return ApiResponse.success(tasks);
    }

    @Operation(summary = "创建定时任务")
    @PostMapping("/task")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Long> createTask(@Valid @RequestBody ScheduleTask task) {
        log.info("创建定时任务: {}", task.getTaskName());
        Long taskId = systemService.createTask(task);
        return ApiResponse.success(taskId);
    }

    @Operation(summary = "更新定时任务")
    @PutMapping("/task")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> updateTask(@Valid @RequestBody ScheduleTask task) {
        log.info("更新定时任务: {}", task.getTaskName());
        systemService.updateTask(task);
        return ApiResponse.success();
    }

    @Operation(summary = "删除定时任务")
    @DeleteMapping("/task/{taskId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> deleteTask(
            @Parameter(description = "任务ID") @PathVariable Long taskId) {
        log.info("删除定时任务: {}", taskId);
        systemService.deleteTask(taskId);
        return ApiResponse.success();
    }

    @Operation(summary = "任务操作")
    @PostMapping("/task/operate")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> operateTask(@Valid @RequestBody TaskOperationRequest request) {
        log.info("任务操作: {}", request.getOperation());
        systemService.operateTask(request);
        return ApiResponse.success();
    }

    // ========== 系统设置 ==========

    @Operation(summary = "获取系统参数设置")
    @GetMapping("/settings")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<SystemSettings> getSystemSettings() {
        log.info("获取系统参数设置");
        SystemSettings settings = systemService.getSystemSettings();
        return ApiResponse.success(settings);
    }

    @Operation(summary = "更新系统参数设置")
    @PutMapping("/settings")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> updateSystemSettings(@Valid @RequestBody SystemSettings settings) {
        log.info("更新系统参数设置");
        systemService.updateSystemSettings(settings);
        return ApiResponse.success();
    }

    // ========== 系统维护 ==========

    @Operation(summary = "初始化系统默认数据")
    @PostMapping("/init")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> initSystemData() {
        log.info("初始化系统默认数据");
        systemService.initSystemData();
        return ApiResponse.success();
    }

    @Operation(summary = "系统重启")
    @PostMapping("/restart")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> restartSystem() {
        log.warn("系统重启请求");
        systemService.restartSystem();
        return ApiResponse.success();
    }

    @Operation(summary = "获取在线用户统计")
    @GetMapping("/online-users")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Map<String, Object>> getOnlineUserStats() {
        log.info("获取在线用户统计");
        Map<String, Object> stats = systemService.getOnlineUserStats();
        return ApiResponse.success(stats);
    }

    @Operation(summary = "强制用户下线")
    @PostMapping("/force-offline/{username}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> forceUserOffline(
            @Parameter(description = "用户名") @PathVariable String username) {
        log.info("强制用户下线: {}", username);
        systemService.forceUserOffline(username);
        return ApiResponse.success();
    }
}
