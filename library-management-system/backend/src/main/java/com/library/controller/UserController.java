package com.library.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.library.dto.ApiResponse;
import com.library.entity.User;
import com.library.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * 用户管理控制器
 * 
 * @author Library Management System
 * @since 2025-01-17
 */
@Slf4j
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Validated
public class UserController {

    private final UserService userService;

    /**
     * 分页查询用户列表
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN') or hasRole('TEACHER') or hasRole('STUDENT')")
    public ApiResponse<IPage<User>> getUserPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) Boolean status,
            @RequestParam(required = false) String department) {
        try {
            Page<User> page = new Page<>(current, size);
            IPage<User> result = userService.getUserPage(page, keyword, role, status, department);
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("查询用户列表失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 根据ID查询用户详情
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN') or #id == authentication.principal")
    public ApiResponse<User> getUserById(@PathVariable @NotNull Long id) {
        try {
            User user = userService.getById(id);
            if (user == null) {
                return ApiResponse.notFound("用户不存在");
            }
            return ApiResponse.success(user);
        } catch (Exception e) {
            log.error("查询用户详情失败: userId={}, error={}", id, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 更新用户信息
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN') or #id == authentication.principal")
    public ApiResponse<User> updateUser(@PathVariable @NotNull Long id, 
                                       @RequestBody User user) {
        try {
            user.setId(id);
            User updatedUser = userService.updateUser(user);
            log.info("用户信息更新成功: userId={}", id);
            return ApiResponse.success(updatedUser, "用户信息更新成功");
        } catch (Exception e) {
            log.error("更新用户信息失败: userId={}, error={}", id, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 删除用户（软删除）
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> deleteUser(@PathVariable @NotNull Long id) {
        try {
            boolean success = userService.removeById(id);
            if (success) {
                log.info("用户删除成功: userId={}", id);
                return ApiResponse.success("用户删除成功");
            } else {
                return ApiResponse.error("用户删除失败");
            }
        } catch (Exception e) {
            log.error("删除用户失败: userId={}, error={}", id, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 批量删除用户
     */
    @DeleteMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> batchDeleteUsers(@RequestBody List<Long> userIds) {
        try {
            boolean success = userService.removeByIds(userIds);
            if (success) {
                log.info("批量删除用户成功: userIds={}", userIds);
                return ApiResponse.success("批量删除用户成功");
            } else {
                return ApiResponse.error("批量删除用户失败");
            }
        } catch (Exception e) {
            log.error("批量删除用户失败: userIds={}, error={}", userIds, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 启用/禁用用户
     */
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> updateUserStatus(@PathVariable @NotNull Long id, 
                                             @RequestBody Map<String, Boolean> request) {
        try {
            Boolean status = request.get("status");
            if (status == null) {
                return ApiResponse.paramError("状态参数不能为空");
            }
            
            boolean success = userService.updateUserStatus(id, status);
            if (success) {
                String action = status ? "启用" : "禁用";
                log.info("{}用户成功: userId={}", action, id);
                return ApiResponse.success(action + "用户成功");
            } else {
                return ApiResponse.error("更新用户状态失败");
            }
        } catch (Exception e) {
            log.error("更新用户状态失败: userId={}, error={}", id, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 批量更新用户状态
     */
    @PutMapping("/batch-status")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> batchUpdateUserStatus(@RequestBody Map<String, Object> request) {
        try {
            @SuppressWarnings("unchecked")
            List<Long> userIds = (List<Long>) request.get("userIds");
            Boolean status = (Boolean) request.get("status");
            
            if (userIds == null || userIds.isEmpty()) {
                return ApiResponse.paramError("用户ID列表不能为空");
            }
            if (status == null) {
                return ApiResponse.paramError("状态参数不能为空");
            }
            
            boolean success = userService.batchUpdateStatus(userIds, status);
            if (success) {
                String action = status ? "启用" : "禁用";
                log.info("批量{}用户成功: userIds={}", action, userIds);
                return ApiResponse.success("批量" + action + "用户成功");
            } else {
                return ApiResponse.error("批量更新用户状态失败");
            }
        } catch (Exception e) {
            log.error("批量更新用户状态失败: error={}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 重置用户密码
     */
    @PutMapping("/{id}/reset-password")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> resetPassword(@PathVariable @NotNull Long id, 
                                          @RequestBody Map<String, String> request) {
        try {
            String newPassword = request.get("newPassword");
            if (newPassword == null || newPassword.trim().isEmpty()) {
                return ApiResponse.paramError("新密码不能为空");
            }
            
            boolean success = userService.resetPassword(id, newPassword);
            if (success) {
                log.info("重置用户密码成功: userId={}", id);
                return ApiResponse.success("重置用户密码成功");
            } else {
                return ApiResponse.error("重置用户密码失败");
            }
        } catch (Exception e) {
            log.error("重置用户密码失败: userId={}, error={}", id, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 修改密码
     */
    @PutMapping("/{id}/change-password")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN') or #id == authentication.principal")
    public ApiResponse<Void> changePassword(@PathVariable @NotNull Long id, 
                                           @RequestBody Map<String, String> request) {
        try {
            String oldPassword = request.get("oldPassword");
            String newPassword = request.get("newPassword");
            
            if (oldPassword == null || oldPassword.trim().isEmpty()) {
                return ApiResponse.paramError("原密码不能为空");
            }
            if (newPassword == null || newPassword.trim().isEmpty()) {
                return ApiResponse.paramError("新密码不能为空");
            }
            
            boolean success = userService.changePassword(id, oldPassword, newPassword);
            if (success) {
                log.info("修改密码成功: userId={}", id);
                return ApiResponse.success("修改密码成功");
            } else {
                return ApiResponse.error("修改密码失败");
            }
        } catch (Exception e) {
            log.error("修改密码失败: userId={}, error={}", id, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 获取用户借阅统计信息
     */
    @GetMapping("/{id}/statistics")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN') or #id == authentication.principal")
    public ApiResponse<User> getUserBorrowStatistics(@PathVariable @NotNull Long id) {
        try {
            User statistics = userService.getUserBorrowStatistics(id);
            return ApiResponse.success(statistics);
        } catch (Exception e) {
            log.error("获取用户借阅统计失败: userId={}, error={}", id, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 获取用户角色统计
     */
    @GetMapping("/role-statistics")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<Map<String, Object>>> getUserRoleStatistics() {
        try {
            List<Map<String, Object>> statistics = userService.getUserRoleStatistics();
            return ApiResponse.success(statistics);
        } catch (Exception e) {
            log.error("获取用户角色统计失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }
}
