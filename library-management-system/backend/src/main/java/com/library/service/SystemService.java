package com.library.service;

import com.library.dto.SystemDto.*;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.List;
import java.util.Map;

/**
 * 系统管理服务接口
 */
public interface SystemService {

    /**
     * 获取所有系统配置
     */
    List<SystemConfig> getAllConfigs();

    /**
     * 根据配置类型获取配置
     */
    List<SystemConfig> getConfigsByType(String configType);

    /**
     * 获取单个配置
     */
    SystemConfig getConfig(String configKey);

    /**
     * 更新系统配置
     */
    void updateConfig(ConfigUpdateRequest request);

    /**
     * 批量更新系统配置
     */
    void batchUpdateConfigs(BatchConfigRequest request);

    /**
     * 重置配置到默认值
     */
    void resetConfig(String configKey);

    /**
     * 分页查询系统日志
     */
    IPage<SystemLog> getSystemLogs(LogSearchRequest request);

    /**
     * 记录系统日志
     */
    void saveLog(SystemLog log);

    /**
     * 清理过期日志
     */
    void cleanExpiredLogs(Integer days);

    /**
     * 导出日志
     */
    byte[] exportLogs(LogSearchRequest request);

    /**
     * 获取系统信息
     */
    SystemInfo getSystemInfo();

    /**
     * 获取系统资源信息
     */
    SystemResource getSystemResource();

    /**
     * 获取系统监控数据
     */
    List<MonitorData> getMonitorData(Integer hours);

    /**
     * 系统健康检查
     */
    HealthCheck healthCheck();

    /**
     * 获取所有备份
     */
    List<BackupInfo> getAllBackups();

    /**
     * 创建数据库备份
     */
    Long createBackup(BackupRequest request);

    /**
     * 恢复数据库
     */
    void restoreDatabase(RestoreRequest request);

    /**
     * 删除备份文件
     */
    void deleteBackup(Long backupId);

    /**
     * 获取备份状态
     */
    BackupInfo getBackupStatus(Long backupId);

    /**
     * 获取缓存信息
     */
    List<CacheInfo> getCacheInfo();

    /**
     * 缓存操作
     */
    void operateCache(CacheOperationRequest request);

    /**
     * 清理所有缓存
     */
    void clearAllCache();

    /**
     * 获取系统通知
     */
    List<SystemNotification> getSystemNotifications();

    /**
     * 发送系统通知
     */
    void sendNotification(NotificationRequest request);

    /**
     * 标记通知已读
     */
    void markNotificationRead(Long notificationId);

    /**
     * 删除通知
     */
    void deleteNotification(Long notificationId);

    /**
     * 获取所有定时任务
     */
    List<ScheduleTask> getAllTasks();

    /**
     * 创建定时任务
     */
    Long createTask(ScheduleTask task);

    /**
     * 更新定时任务
     */
    void updateTask(ScheduleTask task);

    /**
     * 删除定时任务
     */
    void deleteTask(Long taskId);

    /**
     * 任务操作（启动/暂停/停止/执行）
     */
    void operateTask(TaskOperationRequest request);

    /**
     * 获取系统参数设置
     */
    SystemSettings getSystemSettings();

    /**
     * 更新系统参数设置
     */
    void updateSystemSettings(SystemSettings settings);

    /**
     * 初始化系统默认数据
     */
    void initSystemData();

    /**
     * 系统重启
     */
    void restartSystem();

    /**
     * 获取在线用户统计
     */
    Map<String, Object> getOnlineUserStats();

    /**
     * 强制用户下线
     */
    void forceUserOffline(String username);

    /**
     * 获取系统运行状态
     */
    Map<String, Object> getSystemStatus();
}
