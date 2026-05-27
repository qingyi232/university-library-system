package com.library.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.library.dto.LoginRequest;
import com.library.dto.RegisterRequest;
import com.library.entity.User;

import java.util.List;
import java.util.Map;

/**
 * 用户服务接口
 * 
 * @author Library Management System
 * @since 2025-01-17
 */
public interface UserService extends IService<User> {

    /**
     * 用户注册
     */
    User register(RegisterRequest request);

    /**
     * 用户登录
     */
    Map<String, Object> login(LoginRequest request);

    /**
     * 根据用户名获取用户
     */
    User getUserByUsername(String username);

    /**
     * 根据邮箱获取用户
     */
    User getUserByEmail(String email);

    /**
     * 检查用户名是否存在
     */
    boolean isUsernameExists(String username);

    /**
     * 检查邮箱是否存在
     */
    boolean isEmailExists(String email);

    /**
     * 分页查询用户列表
     */
    IPage<User> getUserPage(Page<User> page, String keyword, String role, 
                           Boolean status, String department);

    /**
     * 更新用户信息
     */
    User updateUser(User user);

    /**
     * 修改密码
     */
    boolean changePassword(Long userId, String oldPassword, String newPassword);

    /**
     * 重置密码
     */
    boolean resetPassword(Long userId, String newPassword);

    /**
     * 启用/禁用用户
     */
    boolean updateUserStatus(Long userId, Boolean status);

    /**
     * 批量更新用户状态
     */
    boolean batchUpdateStatus(List<Long> userIds, Boolean status);

    /**
     * 获取用户借阅统计信息
     */
    User getUserBorrowStatistics(Long userId);

    /**
     * 获取用户角色统计
     */
    List<Map<String, Object>> getUserRoleStatistics();

    /**
     * 更新用户最后登录时间
     */
    void updateLastLoginTime(Long userId);

    /**
     * 刷新用户token
     */
    Map<String, Object> refreshToken(String refreshToken);

    /**
     * 用户登出
     */
    void logout(String token);

    /**
     * 验证用户权限
     */
    boolean hasPermission(Long userId, String permission);

    /**
     * 获取用户权限列表
     */
    List<String> getUserPermissions(Long userId);
}
