package com.library.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 系统管理相关DTO
 */
public class SystemDto {

    /**
     * 系统配置
     */
    @Data
    public static class SystemConfig {
        private Long id;                      // 配置ID
        private String configKey;             // 配置键
        private String configValue;           // 配置值
        private String configName;            // 配置名称
        private String description;           // 描述
        private String configType;            // 配置类型：system/business/ui
        private Boolean isSystem;             // 是否系统配置
        private LocalDateTime createdTime;    // 创建时间
        private LocalDateTime updatedTime;    // 更新时间
    }

    /**
     * 系统配置更新请求
     */
    @Data
    public static class ConfigUpdateRequest {
        private String configKey;             // 配置键
        private String configValue;           // 新配置值
        private String description;           // 描述
    }

    /**
     * 批量配置更新请求
     */
    @Data
    public static class BatchConfigRequest {
        private List<ConfigUpdateRequest> configs; // 配置列表
    }

    /**
     * 系统日志
     */
    @Data
    public static class SystemLog {
        private Long id;                      // 日志ID
        private String logType;               // 日志类型：login/operation/error/system
        private String logLevel;              // 日志级别：debug/info/warn/error
        private String title;                 // 日志标题
        private String content;               // 日志内容
        private String operatorId;            // 操作人ID
        private String operatorName;          // 操作人姓名
        private String ipAddress;             // IP地址
        private String userAgent;             // 用户代理
        private String requestUrl;            // 请求URL
        private String requestMethod;         // 请求方法
        private String requestParams;         // 请求参数
        private Long executionTime;           // 执行时间（毫秒）
        private LocalDateTime createdTime;    // 创建时间
    }

    /**
     * 日志查询请求
     */
    @Data
    public static class LogSearchRequest {
        private String logType;               // 日志类型
        private String logLevel;              // 日志级别
        private String keyword;               // 关键词
        private String operatorName;          // 操作人
        private LocalDateTime startTime;      // 开始时间
        private LocalDateTime endTime;        // 结束时间
        private Integer current;              // 当前页
        private Integer size;                 // 页面大小
    }

    /**
     * 系统信息
     */
    @Data
    public static class SystemInfo {
        private String systemName;            // 系统名称
        private String version;               // 系统版本
        private String buildTime;             // 构建时间
        private String javaVersion;           // Java版本
        private String springBootVersion;     // Spring Boot版本
        private LocalDateTime startTime;      // 启动时间
        private Long uptime;                  // 运行时长（秒）
        private String serverInfo;            // 服务器信息
        private SystemResource resource;      // 系统资源
    }

    /**
     * 系统资源信息
     */
    @Data
    public static class SystemResource {
        private MemoryInfo memory;            // 内存信息
        private DiskInfo disk;                // 磁盘信息
        private CpuInfo cpu;                  // CPU信息
        private NetworkInfo network;          // 网络信息
    }

    /**
     * 内存信息
     */
    @Data
    public static class MemoryInfo {
        private Long total;                   // 总内存（字节）
        private Long used;                    // 已用内存
        private Long free;                    // 可用内存
        private Double usageRate;             // 使用率
    }

    /**
     * 磁盘信息
     */
    @Data
    public static class DiskInfo {
        private Long total;                   // 总容量（字节）
        private Long used;                    // 已用容量
        private Long free;                    // 可用容量
        private Double usageRate;             // 使用率
    }

    /**
     * CPU信息
     */
    @Data
    public static class CpuInfo {
        private String name;                  // CPU名称
        private Integer cores;                // 核心数
        private Double usage;                 // CPU使用率
        private Double temperature;           // CPU温度（可选）
    }

    /**
     * 网络信息
     */
    @Data
    public static class NetworkInfo {
        private Long uploadBytes;             // 上传字节数
        private Long downloadBytes;           // 下载字节数
        private Integer connections;          // 当前连接数
    }

    /**
     * 数据备份信息
     */
    @Data
    public static class BackupInfo {
        private Long id;                      // 备份ID
        private String backupName;            // 备份名称
        private String backupType;            // 备份类型：full/incremental
        private String status;                // 状态：pending/running/completed/failed
        private Long fileSize;                // 文件大小（字节）
        private String filePath;              // 文件路径
        private LocalDateTime startTime;      // 开始时间
        private LocalDateTime endTime;        // 结束时间
        private Integer progress;             // 进度百分比
        private String description;           // 描述
        private String errorMessage;          // 错误信息
        private LocalDateTime createdTime;    // 创建时间
    }

    /**
     * 备份请求
     */
    @Data
    public static class BackupRequest {
        private String backupName;            // 备份名称
        private String backupType;            // 备份类型
        private String description;           // 备份描述
        private List<String> includeTables;   // 包含的表
        private Boolean compress;             // 是否压缩
    }

    /**
     * 恢复请求
     */
    @Data
    public static class RestoreRequest {
        private Long backupId;                // 备份ID
        private Boolean overwrite;            // 是否覆盖
        private List<String> includeTables;   // 包含的表
    }

    /**
     * 缓存信息
     */
    @Data
    public static class CacheInfo {
        private String cacheName;             // 缓存名称
        private Long keyCount;                // 键数量
        private Long memoryUsage;             // 内存使用量
        private Double hitRate;               // 命中率
        private Long totalHits;               // 总命中次数
        private Long totalMisses;             // 总未命中次数
    }

    /**
     * 缓存操作请求
     */
    @Data
    public static class CacheOperationRequest {
        private String cacheName;             // 缓存名称
        private String operation;             // 操作类型：clear/refresh/delete
        private String key;                   // 缓存键（可选）
    }

    /**
     * 系统监控数据
     */
    @Data
    public static class MonitorData {
        private LocalDateTime timestamp;      // 时间戳
        private Double cpuUsage;              // CPU使用率
        private Double memoryUsage;           // 内存使用率
        private Double diskUsage;             // 磁盘使用率
        private Integer activeConnections;    // 活跃连接数
        private Integer activeUsers;          // 活跃用户数
        private Long requestCount;            // 请求数量
        private Double avgResponseTime;       // 平均响应时间
    }

    /**
     * 系统健康检查
     */
    @Data
    public static class HealthCheck {
        private String status;                // 整体状态：UP/DOWN
        private Map<String, ComponentHealth> components; // 各组件健康状态
    }

    /**
     * 组件健康状态
     */
    @Data
    public static class ComponentHealth {
        private String status;                // 状态：UP/DOWN
        private String message;               // 状态信息
        private Map<String, Object> details;  // 详细信息
    }

    /**
     * 系统通知
     */
    @Data
    public static class SystemNotification {
        private Long id;                      // 通知ID
        private String title;                 // 通知标题
        private String content;               // 通知内容
        private String type;                  // 通知类型：info/warning/error
        private String targetType;            // 目标类型：all/role/user
        private String targetValue;           // 目标值
        private Boolean isRead;               // 是否已读
        private LocalDateTime validFrom;      // 生效时间
        private LocalDateTime validTo;        // 失效时间
        private LocalDateTime createdTime;    // 创建时间
    }

    /**
     * 通知发送请求
     */
    @Data
    public static class NotificationRequest {
        private String title;                 // 通知标题
        private String content;               // 通知内容
        private String type;                  // 通知类型
        private String targetType;            // 目标类型
        private String targetValue;           // 目标值
        private LocalDateTime validFrom;      // 生效时间
        private LocalDateTime validTo;        // 失效时间
    }

    /**
     * 定时任务信息
     */
    @Data
    public static class ScheduleTask {
        private Long id;                      // 任务ID
        private String taskName;              // 任务名称
        private String taskGroup;             // 任务组
        private String jobClass;              // 任务类
        private String cronExpression;        // Cron表达式
        private String status;                // 状态：running/paused/stopped
        private String description;           // 描述
        private LocalDateTime lastExecuteTime; // 最后执行时间
        private LocalDateTime nextExecuteTime; // 下次执行时间
        private Integer executeCount;         // 执行次数
        private LocalDateTime createdTime;    // 创建时间
    }

    /**
     * 任务执行请求
     */
    @Data
    public static class TaskOperationRequest {
        private Long taskId;                  // 任务ID
        private String operation;             // 操作：start/pause/stop/execute
    }

    /**
     * 系统参数设置
     */
    @Data
    public static class SystemSettings {
        private String siteName;              // 网站名称
        private String siteDescription;       // 网站描述
        private String contactEmail;          // 联系邮箱
        private String contactPhone;          // 联系电话
        private Integer maxBorrowBooks;       // 最大借阅图书数
        private Integer borrowDays;           // 借阅天数
        private Integer renewTimes;           // 最大续借次数
        private Double finePerDay;            // 每日罚金
        private Boolean enableNotification;   // 是否启用通知
        private Boolean enableRegistration;   // 是否允许注册
        private String maintenanceMessage;    // 维护信息
    }
}
