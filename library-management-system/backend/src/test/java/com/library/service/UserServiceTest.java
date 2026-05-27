package com.library.service;

import com.library.dto.UserDto.*;
import com.library.entity.User;
import com.library.entity.enums.UserRole;
import com.library.entity.enums.UserStatus;
import com.library.mapper.UserMapper;
import com.library.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * 用户服务测试
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("用户服务测试")
class UserServiceTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    private User testUser;
    private RegisterRequest registerRequest;

    @BeforeEach
    void setUp() {
        // 准备测试数据
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setPassword("encodedPassword");
        testUser.setRealName("测试用户");
        testUser.setEmail("test@example.com");
        testUser.setPhone("13800138000");
        testUser.setRole(UserRole.STUDENT);
        testUser.setStatus(UserStatus.ACTIVE);
        testUser.setCreatedTime(LocalDateTime.now());

        registerRequest = new RegisterRequest();
        registerRequest.setUsername("newuser");
        registerRequest.setPassword("Password123");
        registerRequest.setRealName("新用户");
        registerRequest.setEmail("newuser@example.com");
        registerRequest.setPhone("13900139000");
        registerRequest.setRole(UserRole.STUDENT);
    }

    @Test
    @DisplayName("用户注册 - 成功")
    void testRegister_Success() {
        // Given
        when(userMapper.selectOne(any())).thenReturn(null); // 用户不存在
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(userMapper.insert(any(User.class))).thenReturn(1);

        // When
        assertDoesNotThrow(() -> {
            userService.register(registerRequest);
        });

        // Then
        verify(userMapper).selectOne(any());
        verify(passwordEncoder).encode("Password123");
        verify(userMapper).insert(any(User.class));
    }

    @Test
    @DisplayName("用户注册 - 用户名已存在")
    void testRegister_UsernameExists() {
        // Given
        when(userMapper.selectOne(any())).thenReturn(testUser); // 用户已存在

        // When & Then
        Exception exception = assertThrows(RuntimeException.class, () -> {
            userService.register(registerRequest);
        });
        
        assertTrue(exception.getMessage().contains("用户名已存在"));
        verify(userMapper).selectOne(any());
        verify(passwordEncoder, never()).encode(anyString());
        verify(userMapper, never()).insert(any(User.class));
    }

    @Test
    @DisplayName("用户登录 - 成功")
    void testLogin_Success() {
        // Given
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("Password123");

        when(userMapper.selectOne(any())).thenReturn(testUser);
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);

        // When
        LoginResponse response = userService.login(loginRequest);

        // Then
        assertNotNull(response);
        assertNotNull(response.getToken());
        assertEquals("testuser", response.getUser().getUsername());
        assertEquals("测试用户", response.getUser().getRealName());
        
        verify(userMapper).selectOne(any());
        verify(passwordEncoder).matches("Password123", "encodedPassword");
    }

    @Test
    @DisplayName("用户登录 - 用户不存在")
    void testLogin_UserNotFound() {
        // Given
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("nonexistent");
        loginRequest.setPassword("Password123");

        when(userMapper.selectOne(any())).thenReturn(null);

        // When & Then
        Exception exception = assertThrows(RuntimeException.class, () -> {
            userService.login(loginRequest);
        });
        
        assertTrue(exception.getMessage().contains("用户不存在"));
        verify(userMapper).selectOne(any());
        verify(passwordEncoder, never()).matches(anyString(), anyString());
    }

    @Test
    @DisplayName("用户登录 - 密码错误")
    void testLogin_WrongPassword() {
        // Given
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("WrongPassword");

        when(userMapper.selectOne(any())).thenReturn(testUser);
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);

        // When & Then
        Exception exception = assertThrows(RuntimeException.class, () -> {
            userService.login(loginRequest);
        });
        
        assertTrue(exception.getMessage().contains("密码错误"));
        verify(userMapper).selectOne(any());
        verify(passwordEncoder).matches("WrongPassword", "encodedPassword");
    }

    @Test
    @DisplayName("用户登录 - 账户被禁用")
    void testLogin_AccountDisabled() {
        // Given
        testUser.setStatus(UserStatus.DISABLED);
        
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("Password123");

        when(userMapper.selectOne(any())).thenReturn(testUser);
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);

        // When & Then
        Exception exception = assertThrows(RuntimeException.class, () -> {
            userService.login(loginRequest);
        });
        
        assertTrue(exception.getMessage().contains("账户已被禁用"));
        verify(userMapper).selectOne(any());
        verify(passwordEncoder).matches("Password123", "encodedPassword");
    }

    @Test
    @DisplayName("根据ID获取用户")
    void testGetUserById() {
        // Given
        when(userMapper.selectById(1L)).thenReturn(testUser);

        // When
        User result = userService.getUserById(1L);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("testuser", result.getUsername());
        assertEquals("测试用户", result.getRealName());
        
        verify(userMapper).selectById(1L);
    }

    @Test
    @DisplayName("根据用户名获取用户")
    void testGetUserByUsername() {
        // Given
        when(userMapper.selectOne(any())).thenReturn(testUser);

        // When
        User result = userService.getUserByUsername("testuser");

        // Then
        assertNotNull(result);
        assertEquals("testuser", result.getUsername());
        
        verify(userMapper).selectOne(any());
    }

    @Test
    @DisplayName("更新用户状态")
    void testUpdateUserStatus() {
        // Given
        UserStatusUpdateRequest request = new UserStatusUpdateRequest();
        request.setUserId(1L);
        request.setStatus(UserStatus.DISABLED);

        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(userMapper.updateById(any(User.class))).thenReturn(1);

        // When
        assertDoesNotThrow(() -> {
            userService.updateUserStatus(request);
        });

        // Then
        verify(userMapper).selectById(1L);
        verify(userMapper).updateById(any(User.class));
        assertEquals(UserStatus.DISABLED, testUser.getStatus());
    }

    @Test
    @DisplayName("修改密码")
    void testChangePassword() {
        // Given
        PasswordChangeRequest request = new PasswordChangeRequest();
        request.setUserId(1L);
        request.setOldPassword("Password123");
        request.setNewPassword("NewPassword123");

        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(passwordEncoder.matches("Password123", "encodedPassword")).thenReturn(true);
        when(passwordEncoder.encode("NewPassword123")).thenReturn("newEncodedPassword");
        when(userMapper.updateById(any(User.class))).thenReturn(1);

        // When
        assertDoesNotThrow(() -> {
            userService.changePassword(request);
        });

        // Then
        verify(userMapper).selectById(1L);
        verify(passwordEncoder).matches("Password123", "encodedPassword");
        verify(passwordEncoder).encode("NewPassword123");
        verify(userMapper).updateById(any(User.class));
    }

    @Test
    @DisplayName("修改密码 - 旧密码错误")
    void testChangePassword_WrongOldPassword() {
        // Given
        PasswordChangeRequest request = new PasswordChangeRequest();
        request.setUserId(1L);
        request.setOldPassword("WrongPassword");
        request.setNewPassword("NewPassword123");

        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(passwordEncoder.matches("WrongPassword", "encodedPassword")).thenReturn(false);

        // When & Then
        Exception exception = assertThrows(RuntimeException.class, () -> {
            userService.changePassword(request);
        });
        
        assertTrue(exception.getMessage().contains("旧密码错误"));
        verify(userMapper).selectById(1L);
        verify(passwordEncoder).matches("WrongPassword", "encodedPassword");
        verify(passwordEncoder, never()).encode(anyString());
        verify(userMapper, never()).updateById(any(User.class));
    }

    @Test
    @DisplayName("用户统计")
    void testGetUserStatistics() {
        // When
        UserStatistics statistics = userService.getUserStatistics();

        // Then
        assertNotNull(statistics);
        assertTrue(statistics.getTotalUsers() >= 0);
        assertTrue(statistics.getActiveUsers() >= 0);
        assertTrue(statistics.getDisabledUsers() >= 0);
        assertNotNull(statistics.getRoleStatistics());
    }
}
