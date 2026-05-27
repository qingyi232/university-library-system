package com.library.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import javax.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;

/**
 * 用户实体类
 * 
 * @author Library Management System
 * @since 2025-01-17
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("sys_user")
public class User implements UserDetails {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 50, message = "用户名长度在3-50个字符")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, message = "密码长度不能少于6位")
    private String password;

    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    private String email;

    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    @NotBlank(message = "真实姓名不能为空")
    private String realName;

    private String studentId;

    private Role role = Role.STUDENT;

    private Boolean status = true;

    private String avatar;

    private String department;

    private String grade;

    private Integer maxBorrowBooks = 5;

    private Integer borrowDays = 30;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;

    @TableLogic
    @TableField(fill = FieldFill.INSERT)
    private Boolean deleted = false;

    /**
     * 用户角色枚举
     */
    public enum Role {
        ADMIN("管理员"),
        LIBRARIAN("图书管理员"), 
        TEACHER("教师"),
        STUDENT("学生");

        private final String description;

        Role(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    // ==================== Spring Security UserDetails 接口实现 ====================

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return status;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return status && !deleted;
    }

    // ==================== 业务方法 ====================

    /**
     * 是否为管理员
     */
    public boolean isAdmin() {
        return Role.ADMIN.equals(this.role);
    }

    /**
     * 是否为图书管理员
     */
    public boolean isLibrarian() {
        return Role.LIBRARIAN.equals(this.role);
    }

    /**
     * 是否为教师
     */
    public boolean isTeacher() {
        return Role.TEACHER.equals(this.role);
    }

    /**
     * 是否为学生
     */
    public boolean isStudent() {
        return Role.STUDENT.equals(this.role);
    }

    /**
     * 获取角色中文名称
     */
    public String getRoleDescription() {
        return role != null ? role.getDescription() : "";
    }
}
