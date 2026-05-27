package com.library.dto;

import lombok.Data;
import javax.validation.constraints.*;

/**
 * 用户登录请求DTO
 * 
 * @author Library Management System
 * @since 2025-01-17
 */
@Data
public class LoginRequest {

    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;

    /**
     * 验证码（可选）
     */
    private String captcha;

    /**
     * 记住我
     */
    private Boolean rememberMe = false;
}
