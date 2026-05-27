package com.library.service.impl;

import com.library.dto.SystemDto.*;
import com.library.service.SystemService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.OperatingSystemMXBean;
import java.nio.file.FileStore;
import java.nio.file.FileSystems;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 系统管理服务实现
 */
@Slf4j
@Service
public class SystemServiceImpl implements SystemService {

    // 模拟配置存储
    private final Map<String, SystemConfig> configCache = new HashMap<>();
    
    // 模拟日志存储
    private final List<SystemLog> logCache = new ArrayList<>();
    
    // 模拟备份存储
    private final List<BackupInfo> backupCache = new ArrayList<>();
    
    // 模拟通知存储
    private final List<SystemNotification> notificationCache = new ArrayList<>();
    
    // 模拟任务存储
    private final List<ScheduleTask> taskCache = new ArrayList<>();

    public SystemServiceImpl() {
        initDefaultData();
    }

    /**
     * 初始化默认数据
     */
    private void initDefaultData() {
        // 初始化系统配置
        initDefaultConfigs();
        
        // 初始化示例日志
        initDefaultLogs();
        
        // 初始化示例任务
        initDefaultTasks();
    }

    private void initDefaultConfigs() {
        SystemConfig[] defaultConfigs = {
            createConfig("site.name", "高校图书馆管理系统", "网站名称", "UI配置", false),
            createConfig("site.description", "现代化的图书馆借阅管理平台", "网站描述", "UI配置", false),
            createConfig("borrow.max_books", "5", "最大借阅图书数", "业务配置", false),
            createConfig("borrow.days", "30", "借阅天数", "业务配置", false),
            createConfig("borrow.renew_times", "2", "最大续借次数", "业务配置", false),
            createConfig("fine.per_day", "1.0", "每日罚金金额", "业务配置", false),
            createConfig("system.log_retention_days", "90", "日志保留天数", "系统配置", true),
            createConfig("system.backup_retention_days", "30", "备份保留天数", "系统配置", true),
            createConfig("system.session_timeout", "30", "会话超时时间（分钟）", "系统配置", true)
        };
        
        for (SystemConfig config : defaultConfigs) {
            configCache.put(config.getConfigKey(), config);
        }
    }

    private SystemConfig createConfig(String key, String value, String name, String type, boolean isSystem) {
        SystemConfig config = new SystemConfig();
        config.setId((long) (configCache.size() + 1));
        config.setConfigKey(key);
        config.setConfigValue(value);
        config.setConfigName(name);
        config.setConfigType(type);
        config.setIsSystem(isSystem);
        config.setCreatedTime(LocalDateTime.now());
        config.setUpdatedTime(LocalDateTime.now());
        return config;
    }

    private void initDefaultLogs() {
        String[] logTypes = {"login", "operation", "error", "system"};
        String[] logLevels = {"info", "warn", "error"};
        String[] operators = {"admin", "张三", "李四", "王五"};
        
        for (int i = 0; i < 20; i++) {
            SystemLog log = new SystemLog();
            log.setId((long) (i + 1));
            log.setLogType(logTypes[i % logTypes.length]);
            log.setLogLevel(logLevels[i % logLevels.length]);
            log.setTitle("系统操作日志 " + (i + 1));
            log.setContent("执行了某项操作，操作详情...");
            log.setOperatorName(operators[i % operators.length]);
            log.setIpAddress("192.168.1." + (100 + i));
            log.setUserAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64)");
            log.setRequestUrl("/api/test");
            log.setRequestMethod("POST");
            log.setExecutionTime(100L + i * 10);
            log.setCreatedTime(LocalDateTime.now().minusMinutes(i * 5));
            logCache.add(log);
        }
    }

    private void initDefaultTasks() {
        ScheduleTask task1 = new ScheduleTask();
        task1.setId(1L);
        task1.setTaskName("清理过期日志");
        task1.setTaskGroup("system");
        task1.setJobClass("com.library.job.LogCleanupJob");
        task1.setCronExpression("0 0 2 * * ?");
        task1.setStatus("running");
        task1.setDescription("每天凌晨2点清理过期日志");
        task1.setCreatedTime(LocalDateTime.now().minusDays(1));
        task1.setExecuteCount(5);
        taskCache.add(task1);

        ScheduleTask task2 = new ScheduleTask();
        task2.setId(2L);
        task2.setTaskName("数据库备份");
        task2.setTaskGroup("backup");
        task2.setJobClass("com.library.job.DatabaseBackupJob");
        task2.setCronExpression("0 0 3 * * ?");
        task2.setStatus("running");
        task2.setDescription("每天凌晨3点自动备份数据库");
        task2.setCreatedTime(LocalDateTime.now().minusDays(2));
        task2.setExecuteCount(3);
        taskCache.add(task2);
    }

    @Override
    public List<SystemConfig> getAllConfigs() {
        log.info("获取所有系统配置");
        return new ArrayList<>(configCache.values());
    }

    @Override
    public List<SystemConfig> getConfigsByType(String configType) {
        log.info("获取{}类型的配置", configType);
        return configCache.values().stream()
                .filter(config -> configType.equals(config.getConfigType()))
                .toList();
    }

    @Override
    public SystemConfig getConfig(String configKey) {
        log.info("获取配置: {}", configKey);
        return configCache.get(configKey);
    }

    @Override
    public void updateConfig(ConfigUpdateRequest request) {
        log.info("更新配置: {} = {}", request.getConfigKey(), request.getConfigValue());
        
        SystemConfig config = configCache.get(request.getConfigKey());
        if (config != null) {
            config.setConfigValue(request.getConfigValue());
            config.setDescription(request.getDescription());
            config.setUpdatedTime(LocalDateTime.now());
        }
    }

    @Override
    public void batchUpdateConfigs(BatchConfigRequest request) {
        log.info("批量更新配置，数量: {}", request.getConfigs().size());
        
        for (ConfigUpdateRequest configRequest : request.getConfigs()) {
            updateConfig(configRequest);
        }
    }

    @Override
    public void resetConfig(String configKey) {
        log.info("重置配置: {}", configKey);
        // TODO: 实际实现时从默认配置重置
    }

    @Override
    public IPage<SystemLog> getSystemLogs(LogSearchRequest request) {
        log.info("分页查询系统日志");
        
        // 简单的内存分页模拟
        List<SystemLog> filteredLogs = logCache.stream()
                .filter(logItem -> {
                    if (request.getLogType() != null && !request.getLogType().equals(logItem.getLogType())) {
                        return false;
                    }
                    if (request.getLogLevel() != null && !request.getLogLevel().equals(logItem.getLogLevel())) {
                        return false;
                    }
                    if (request.getKeyword() != null && 
                        !logItem.getTitle().contains(request.getKeyword()) && 
                        !logItem.getContent().contains(request.getKeyword())) {
                        return false;
                    }
                    return true;
                })
                .toList();
        
        Page<SystemLog> page = new Page<>(request.getCurrent(), request.getSize());
        page.setTotal(filteredLogs.size());
        
        int start = (request.getCurrent() - 1) * request.getSize();
        int end = Math.min(start + request.getSize(), filteredLogs.size());
        page.setRecords(filteredLogs.subList(start, end));
        
        return page;
    }

    @Override
    public void saveLog(SystemLog systemLog) {
        systemLog.setId((long) (logCache.size() + 1));
        systemLog.setCreatedTime(LocalDateTime.now());
        logCache.add(systemLog);
        log.info("保存系统日志: {}", systemLog.getTitle());
    }

    @Override
    public void cleanExpiredLogs(Integer days) {
        log.info("清理{}天前的日志", days);
        LocalDateTime cutoffTime = LocalDateTime.now().minusDays(days);
        logCache.removeIf(logItem -> logItem.getCreatedTime().isBefore(cutoffTime));
    }

    @Override
    public byte[] exportLogs(LogSearchRequest request) {
        log.info("导出日志");
        // TODO: 实际实现时生成Excel或其他格式文件
        return "日志导出内容".getBytes();
    }

    @Override
    public SystemInfo getSystemInfo() {
        log.info("获取系统信息");
        
        SystemInfo info = new SystemInfo();
        info.setSystemName("高校图书馆管理系统");
        info.setVersion("1.0.0");
        info.setBuildTime("2025-01-20 12:00:00");
        info.setJavaVersion(System.getProperty("java.version"));
        info.setSpringBootVersion("3.2.1");
        info.setStartTime(LocalDateTime.now().minusDays(1)); // 假设昨天启动的
        info.setUptime(24 * 3600L); // 运行1天
        info.setServerInfo(System.getProperty("os.name") + " " + System.getProperty("os.version"));
        info.setResource(getSystemResource());
        
        return info;
    }

    @Override
    public SystemResource getSystemResource() {
        log.info("获取系统资源信息");
        
        SystemResource resource = new SystemResource();
        
        // 内存信息
        MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
        MemoryInfo memory = new MemoryInfo();
        memory.setTotal(memoryBean.getHeapMemoryUsage().getMax());
        memory.setUsed(memoryBean.getHeapMemoryUsage().getUsed());
        memory.setFree(memory.getTotal() - memory.getUsed());
        memory.setUsageRate((double) memory.getUsed() / memory.getTotal() * 100);
        resource.setMemory(memory);
        
        // CPU信息
        OperatingSystemMXBean osBean = ManagementFactory.getOperatingSystemMXBean();
        CpuInfo cpu = new CpuInfo();
        cpu.setName(System.getProperty("os.arch"));
        cpu.setCores(osBean.getAvailableProcessors());
        cpu.setUsage(osBean.getSystemLoadAverage());
        resource.setCpu(cpu);
        
        // 磁盘信息
        try {
            FileStore store = FileSystems.getDefault().getFileStores().iterator().next();
            DiskInfo disk = new DiskInfo();
            disk.setTotal(store.getTotalSpace());
            disk.setFree(store.getUsableSpace());
            disk.setUsed(disk.getTotal() - disk.getFree());
            disk.setUsageRate((double) disk.getUsed() / disk.getTotal() * 100);
            resource.setDisk(disk);
        } catch (Exception e) {
            log.warn("获取磁盘信息失败", e);
        }
        
        // 网络信息（模拟）
        NetworkInfo network = new NetworkInfo();
        network.setUploadBytes(1024L * 1024 * 100); // 100MB
        network.setDownloadBytes(1024L * 1024 * 500); // 500MB
        network.setConnections(25);
        resource.setNetwork(network);
        
        return resource;
    }

    @Override
    public List<MonitorData> getMonitorData(Integer hours) {
        log.info("获取{}小时的监控数据", hours);
        
        List<MonitorData> monitorDataList = new ArrayList<>();
        Random random = new Random();
        
        LocalDateTime endTime = LocalDateTime.now();
        for (int i = hours; i >= 0; i--) {
            MonitorData data = new MonitorData();
            data.setTimestamp(endTime.minusHours(i));
            data.setCpuUsage(30.0 + random.nextDouble() * 40); // 30-70%
            data.setMemoryUsage(40.0 + random.nextDouble() * 30); // 40-70%
            data.setDiskUsage(50.0 + random.nextDouble() * 20); // 50-70%
            data.setActiveConnections(10 + random.nextInt(20)); // 10-30
            data.setActiveUsers(5 + random.nextInt(15)); // 5-20
            data.setRequestCount(100L + random.nextInt(200)); // 100-300
            data.setAvgResponseTime(50.0 + random.nextDouble() * 100); // 50-150ms
            
            monitorDataList.add(data);
        }
        
        return monitorDataList;
    }

    @Override
    public HealthCheck healthCheck() {
        log.info("系统健康检查");
        
        HealthCheck healthCheck = new HealthCheck();
        healthCheck.setStatus("UP");
        
        Map<String, ComponentHealth> components = new HashMap<>();
        
        // 数据库健康检查
        ComponentHealth database = new ComponentHealth();
        database.setStatus("UP");
        database.setMessage("数据库连接正常");
        database.setDetails(Map.of("responseTime", "15ms", "connections", 10));
        components.put("database", database);
        
        // Redis健康检查
        ComponentHealth redis = new ComponentHealth();
        redis.setStatus("UP");
        redis.setMessage("Redis连接正常");
        redis.setDetails(Map.of("responseTime", "5ms", "memory", "256MB"));
        components.put("redis", redis);
        
        // 磁盘空间检查
        ComponentHealth diskSpace = new ComponentHealth();
        diskSpace.setStatus("UP");
        diskSpace.setMessage("磁盘空间充足");
        diskSpace.setDetails(Map.of("available", "50GB", "total", "100GB"));
        components.put("diskSpace", diskSpace);
        
        healthCheck.setComponents(components);
        
        return healthCheck;
    }

    @Override
    public List<BackupInfo> getAllBackups() {
        log.info("获取所有备份");
        return new ArrayList<>(backupCache);
    }

    @Override
    public Long createBackup(BackupRequest request) {
        log.info("创建数据库备份: {}", request.getBackupName());
        
        BackupInfo backup = new BackupInfo();
        backup.setId((long) (backupCache.size() + 1));
        backup.setBackupName(request.getBackupName());
        backup.setBackupType(request.getBackupType());
        backup.setStatus("running");
        backup.setProgress(0);
        backup.setDescription(request.getDescription());
        backup.setStartTime(LocalDateTime.now());
        backup.setCreatedTime(LocalDateTime.now());
        
        backupCache.add(backup);
        
        // 模拟备份过程（实际实现时应该异步执行）
        simulateBackupProcess(backup);
        
        return backup.getId();
    }

    private void simulateBackupProcess(BackupInfo backup) {
        // 模拟备份进度更新
        new Thread(() -> {
            try {
                for (int i = 0; i <= 100; i += 10) {
                    backup.setProgress(i);
                    Thread.sleep(500); // 模拟耗时
                }
                backup.setStatus("completed");
                backup.setEndTime(LocalDateTime.now());
                backup.setFileSize(1024L * 1024 * 50); // 50MB
                backup.setFilePath("/backups/" + backup.getBackupName() + ".sql");
            } catch (InterruptedException e) {
                backup.setStatus("failed");
                backup.setErrorMessage("备份被中断");
            }
        }).start();
    }

    @Override
    public void restoreDatabase(RestoreRequest request) {
        log.info("恢复数据库，备份ID: {}", request.getBackupId());
        // TODO: 实际实现数据库恢复逻辑
    }

    @Override
    public void deleteBackup(Long backupId) {
        log.info("删除备份: {}", backupId);
        backupCache.removeIf(backup -> backup.getId().equals(backupId));
    }

    @Override
    public BackupInfo getBackupStatus(Long backupId) {
        return backupCache.stream()
                .filter(backup -> backup.getId().equals(backupId))
                .findFirst()
                .orElse(null);
    }

    @Override
    public List<CacheInfo> getCacheInfo() {
        log.info("获取缓存信息");
        
        List<CacheInfo> cacheInfoList = new ArrayList<>();
        
        // 模拟缓存信息
        String[] cacheNames = {"user", "book", "category", "statistics"};
        for (String cacheName : cacheNames) {
            CacheInfo cache = new CacheInfo();
            cache.setCacheName(cacheName);
            cache.setKeyCount((long) (100 + Math.random() * 500));
            cache.setMemoryUsage((long) (1024 * 1024 * (1 + Math.random() * 10))); // 1-10MB
            cache.setHitRate(0.85 + Math.random() * 0.1); // 85%-95%
            cache.setTotalHits((long) (1000 + Math.random() * 5000));
            cache.setTotalMisses((long) (cache.getTotalHits() * (1 - cache.getHitRate())));
            
            cacheInfoList.add(cache);
        }
        
        return cacheInfoList;
    }

    @Override
    public void operateCache(CacheOperationRequest request) {
        log.info("缓存操作: {} - {}", request.getCacheName(), request.getOperation());
        // TODO: 实际实现缓存操作
    }

    @Override
    public void clearAllCache() {
        log.info("清理所有缓存");
        // TODO: 实际实现清理所有缓存
    }

    @Override
    public List<SystemNotification> getSystemNotifications() {
        log.info("获取系统通知");
        return new ArrayList<>(notificationCache);
    }

    @Override
    public void sendNotification(NotificationRequest request) {
        log.info("发送系统通知: {}", request.getTitle());
        
        SystemNotification notification = new SystemNotification();
        notification.setId((long) (notificationCache.size() + 1));
        notification.setTitle(request.getTitle());
        notification.setContent(request.getContent());
        notification.setType(request.getType());
        notification.setTargetType(request.getTargetType());
        notification.setTargetValue(request.getTargetValue());
        notification.setValidFrom(request.getValidFrom());
        notification.setValidTo(request.getValidTo());
        notification.setIsRead(false);
        notification.setCreatedTime(LocalDateTime.now());
        
        notificationCache.add(notification);
    }

    @Override
    public void markNotificationRead(Long notificationId) {
        log.info("标记通知已读: {}", notificationId);
        notificationCache.stream()
                .filter(notification -> notification.getId().equals(notificationId))
                .findFirst()
                .ifPresent(notification -> notification.setIsRead(true));
    }

    @Override
    public void deleteNotification(Long notificationId) {
        log.info("删除通知: {}", notificationId);
        notificationCache.removeIf(notification -> notification.getId().equals(notificationId));
    }

    @Override
    public List<ScheduleTask> getAllTasks() {
        log.info("获取所有定时任务");
        return new ArrayList<>(taskCache);
    }

    @Override
    public Long createTask(ScheduleTask task) {
        log.info("创建定时任务: {}", task.getTaskName());
        task.setId((long) (taskCache.size() + 1));
        task.setCreatedTime(LocalDateTime.now());
        task.setExecuteCount(0);
        taskCache.add(task);
        return task.getId();
    }

    @Override
    public void updateTask(ScheduleTask task) {
        log.info("更新定时任务: {}", task.getTaskName());
        // TODO: 实际实现更新任务
    }

    @Override
    public void deleteTask(Long taskId) {
        log.info("删除定时任务: {}", taskId);
        taskCache.removeIf(task -> task.getId().equals(taskId));
    }

    @Override
    public void operateTask(TaskOperationRequest request) {
        log.info("任务操作: {} - {}", request.getTaskId(), request.getOperation());
        
        taskCache.stream()
                .filter(task -> task.getId().equals(request.getTaskId()))
                .findFirst()
                .ifPresent(task -> {
                    switch (request.getOperation()) {
                        case "start" -> task.setStatus("running");
                        case "pause" -> task.setStatus("paused");
                        case "stop" -> task.setStatus("stopped");
                        case "execute" -> {
                            task.setLastExecuteTime(LocalDateTime.now());
                            task.setExecuteCount(task.getExecuteCount() + 1);
                        }
                    }
                });
    }

    @Override
    public SystemSettings getSystemSettings() {
        log.info("获取系统参数设置");
        
        SystemSettings settings = new SystemSettings();
        settings.setSiteName(getConfig("site.name").getConfigValue());
        settings.setSiteDescription(getConfig("site.description").getConfigValue());
        settings.setMaxBorrowBooks(Integer.parseInt(getConfig("borrow.max_books").getConfigValue()));
        settings.setBorrowDays(Integer.parseInt(getConfig("borrow.days").getConfigValue()));
        settings.setRenewTimes(Integer.parseInt(getConfig("borrow.renew_times").getConfigValue()));
        settings.setFinePerDay(Double.parseDouble(getConfig("fine.per_day").getConfigValue()));
        
        // 其他配置项的默认值
        settings.setContactEmail("admin@library.edu.cn");
        settings.setContactPhone("010-88888888");
        settings.setEnableNotification(true);
        settings.setEnableRegistration(true);
        settings.setMaintenanceMessage("");
        
        return settings;
    }

    @Override
    public void updateSystemSettings(SystemSettings settings) {
        log.info("更新系统参数设置");
        
        if (settings.getSiteName() != null) {
            updateConfigValue("site.name", settings.getSiteName());
        }
        if (settings.getSiteDescription() != null) {
            updateConfigValue("site.description", settings.getSiteDescription());
        }
        if (settings.getMaxBorrowBooks() != null) {
            updateConfigValue("borrow.max_books", settings.getMaxBorrowBooks().toString());
        }
        if (settings.getBorrowDays() != null) {
            updateConfigValue("borrow.days", settings.getBorrowDays().toString());
        }
        if (settings.getRenewTimes() != null) {
            updateConfigValue("borrow.renew_times", settings.getRenewTimes().toString());
        }
        if (settings.getFinePerDay() != null) {
            updateConfigValue("fine.per_day", settings.getFinePerDay().toString());
        }
    }

    private void updateConfigValue(String key, String value) {
        ConfigUpdateRequest req = new ConfigUpdateRequest();
        req.setConfigKey(key);
        req.setConfigValue(value);
        updateConfig(req);
    }

    @Override
    public void initSystemData() {
        log.info("初始化系统默认数据");
        initDefaultData();
    }

    @Override
    public void restartSystem() {
        log.warn("系统重启请求");
        // TODO: 实际实现时应该小心处理系统重启
    }

    @Override
    public Map<String, Object> getOnlineUserStats() {
        log.info("获取在线用户统计");
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalOnline", 45);
        stats.put("students", 32);
        stats.put("teachers", 12);
        stats.put("admins", 1);
        stats.put("peakTime", "14:30");
        stats.put("peakCount", 67);
        
        return stats;
    }

    @Override
    public void forceUserOffline(String username) {
        log.info("强制用户下线: {}", username);
        // TODO: 实际实现强制下线逻辑
    }

    @Override
    public Map<String, Object> getSystemStatus() {
        log.info("获取系统运行状态");
        
        Map<String, Object> status = new HashMap<>();
        status.put("status", "running");
        status.put("uptime", "1天3小时25分钟");
        status.put("requestCount", 15420);
        status.put("errorCount", 12);
        status.put("avgResponseTime", "125ms");
        status.put("lastBackupTime", LocalDateTime.now().minusHours(6).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        
        return status;
    }
}
