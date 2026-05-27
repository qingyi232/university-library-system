package com.library.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.library.entity.User;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

/**
 * 用户数据访问层
 * 
 * @author Library Management System
 * @since 2025-01-17
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    /**
     * 根据用户名查找用户
     */
    @Select("SELECT * FROM sys_user WHERE username = #{username} AND deleted = 0")
    User findByUsername(@Param("username") String username);

    /**
     * 根据邮箱查找用户
     */
    @Select("SELECT * FROM sys_user WHERE email = #{email} AND deleted = 0")
    User findByEmail(@Param("email") String email);

    /**
     * 根据学号/工号查找用户
     */
    @Select("SELECT * FROM sys_user WHERE student_id = #{studentId} AND deleted = 0")
    User findByStudentId(@Param("studentId") String studentId);

    /**
     * 分页查询用户列表
     */
    @Select("<script>" +
            "SELECT u.*, " +
            "(SELECT COUNT(*) FROM borrow_record br WHERE br.user_id = u.id AND br.status = 'BORROWED' AND br.deleted = 0) as current_borrow_count " +
            "FROM sys_user u WHERE u.deleted = 0 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND (u.username LIKE CONCAT('%', #{keyword}, '%') " +
            "OR u.real_name LIKE CONCAT('%', #{keyword}, '%') " +
            "OR u.email LIKE CONCAT('%', #{keyword}, '%') " +
            "OR u.student_id LIKE CONCAT('%', #{keyword}, '%')) " +
            "</if>" +
            "<if test='role != null and role != \"\"'>" +
            "AND u.role = #{role} " +
            "</if>" +
            "<if test='status != null'>" +
            "AND u.status = #{status} " +
            "</if>" +
            "<if test='department != null and department != \"\"'>" +
            "AND u.department LIKE CONCAT('%', #{department}, '%') " +
            "</if>" +
            "ORDER BY u.created_time DESC" +
            "</script>")
    IPage<User> selectUserPage(Page<User> page, 
                              @Param("keyword") String keyword,
                              @Param("role") String role,
                              @Param("status") Boolean status,
                              @Param("department") String department);

    /**
     * 统计各角色用户数量
     */
    @Select("SELECT role as name, COUNT(*) as value FROM sys_user WHERE deleted = 0 AND status = 1 GROUP BY role")
    List<Map<String, Object>> countUsersByRole();

    /**
     * 获取用户借阅统计信息
     */
    @Select("SELECT " +
            "u.id, u.username, u.real_name, u.role, " +
            "(SELECT COUNT(*) FROM borrow_record br WHERE br.user_id = u.id AND br.deleted = 0) as total_borrow_count, " +
            "(SELECT COUNT(*) FROM borrow_record br WHERE br.user_id = u.id AND br.status = 'BORROWED' AND br.deleted = 0) as current_borrow_count, " +
            "(SELECT COUNT(*) FROM borrow_record br WHERE br.user_id = u.id AND br.status = 'OVERDUE' AND br.deleted = 0) as overdue_count " +
            "FROM sys_user u WHERE u.id = #{userId} AND u.deleted = 0")
    User getUserBorrowStatistics(@Param("userId") Long userId);

    /**
     * 更新用户最后登录时间
     */
    @Update("UPDATE sys_user SET updated_time = NOW() WHERE id = #{userId}")
    int updateLastLoginTime(@Param("userId") Long userId);

    /**
     * 批量更新用户状态
     */
    @Update("<script>" +
            "UPDATE sys_user SET status = #{status} WHERE id IN " +
            "<foreach collection='userIds' item='id' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach>" +
            "</script>")
    int batchUpdateStatus(@Param("userIds") List<Long> userIds, @Param("status") Boolean status);

    /**
     * 重置用户密码
     */
    @Update("UPDATE sys_user SET password = #{newPassword} WHERE id = #{userId}")
    int resetPassword(@Param("userId") Long userId, @Param("newPassword") String newPassword);
}
