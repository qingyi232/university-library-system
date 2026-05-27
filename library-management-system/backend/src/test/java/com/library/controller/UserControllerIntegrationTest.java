package com.library.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.library.dto.UserDto.*;
import com.library.entity.enums.UserRole;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 用户控制器集成测试
 */
@SpringBootTest
@AutoConfigureWebMvc
@ActiveProfiles("test")
@Transactional
@DisplayName("用户控制器集成测试")
class UserControllerIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    @DisplayName("用户注册接口测试")
    void testRegisterUser() throws Exception {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("integration_test_user");
        request.setPassword("TestPassword123");
        request.setRealName("集成测试用户");
        request.setEmail("integration@test.com");
        request.setPhone("13800138001");
        request.setRole(UserRole.STUDENT);

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("操作成功"));
    }

    @Test
    @DisplayName("用户登录接口测试")
    void testLoginUser() throws Exception {
        // 先注册一个用户
        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setUsername("login_test_user");
        registerRequest.setPassword("TestPassword123");
        registerRequest.setRealName("登录测试用户");
        registerRequest.setEmail("login@test.com");
        registerRequest.setPhone("13800138002");
        registerRequest.setRole(UserRole.STUDENT);

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)));

        // 然后测试登录
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("login_test_user");
        loginRequest.setPassword("TestPassword123");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpected(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.token").exists())
                .andExpect(jsonPath("$.data.user.username").value("login_test_user"))
                .andExpect(jsonPath("$.data.user.realName").value("登录测试用户"));
    }

    @Test
    @DisplayName("获取用户信息接口测试")
    @WithMockUser(username = "admin", authorities = {"admin"})
    void testGetUserInfo() throws Exception {
        mockMvc.perform(get("/api/users/info")
                .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("用户注册 - 参数验证失败")
    void testRegisterUser_ValidationFailed() throws Exception {
        RegisterRequest request = new RegisterRequest();
        // 故意不设置必填字段
        request.setUsername(""); // 空用户名
        request.setPassword("123"); // 密码太短

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isBadRequest()); // 400 参数验证失败
    }

    @Test
    @DisplayName("用户登录 - 认证失败")
    void testLoginUser_AuthenticationFailed() throws Exception {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("nonexistent_user");
        loginRequest.setPassword("WrongPassword");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andDo(print())
                .andExpect(status().is4xxClientError()) // 认证失败
                .andExpect(jsonPath("$.code").value(401));
    }

    @Test
    @DisplayName("未授权访问受保护资源")
    void testUnauthorizedAccess() throws Exception {
        mockMvc.perform(get("/api/users/list")
                .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isUnauthorized()); // 401 未授权
    }

    @Test
    @DisplayName("权限不足访问管理员资源")
    @WithMockUser(username = "student", authorities = {"student"})
    void testInsufficientPermission() throws Exception {
        mockMvc.perform(get("/api/users/list")
                .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isForbidden()); // 403 权限不足
    }
}
