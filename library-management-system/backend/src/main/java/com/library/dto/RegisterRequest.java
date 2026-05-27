package com.library.dto;

import com.library.entity.User;
import lombok.Data;
import javax.validation.constraints.*;

/**
 * 用户注册请求DTO
 * 
 * @author Library Management System
 * @since 2025-01-17
 */
@Data
public class RegisterRequest {

    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 50, message = "用户名长度在3-50个字符")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "用户名只能包含字母、数字和下划线")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 20, message = "密码长度在6-20个字符")
    private String password;

    @NotBlank(message = "确认密码不能为空")
    private String confirmPassword;

    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    private String email;

    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    @NotBlank(message = "真实姓名不能为空")
    @Size(min = 2, max = 20, message = "真实姓名长度在2-20个字符")
    private String realName;

    private String studentId;

    @NotNull(message = "用户角色不能为空")
    private User.Role role;

    private String department;

    private String grade;

    /**
     * 验证码
     */
    private String captcha;

    /**
     * 验证密码确认
     */
    public boolean isPasswordMatched() {
        return password != null && password.equals(confirmPassword);
    }
}
