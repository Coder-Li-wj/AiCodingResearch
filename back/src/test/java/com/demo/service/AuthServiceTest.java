package com.demo.service;

import com.demo.dto.LoginResponse;
import com.demo.entity.SysUser;
import com.demo.mapper.SysUserMapper;
import com.demo.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private SysUserMapper sysUserMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(sysUserMapper, passwordEncoder, jwtUtil);
    }

    @Test
    void loginSuccessShouldReturnTokenAndUserInfo() {
        SysUser user = new SysUser();
        user.setId(1L);
        user.setUsername("testuser");
        user.setPassword("$2a$10$hashedpassword");
        user.setName("张建国");
        user.setStoreName("朝阳旗舰店");
        user.setStoreId(1L);
        user.setStatus(1);

        when(sysUserMapper.selectOne(any())).thenReturn(user);
        when(passwordEncoder.matches("123456", user.getPassword())).thenReturn(true);
        when(jwtUtil.generateToken(1L, "testuser", 1L)).thenReturn("test-jwt-token");

        LoginResponse resp = authService.login("testuser", "123456");

        assertNotNull(resp);
        assertEquals("test-jwt-token", resp.getToken());
        assertEquals("张建国", resp.getUserName());
        assertEquals("朝阳旗舰店", resp.getStoreName());
    }

    @Test
    void loginWithWrongPasswordShouldThrowException() {
        SysUser user = new SysUser();
        user.setId(1L);
        user.setPassword("$2a$10$hashedpassword");
        user.setStatus(1);

        when(sysUserMapper.selectOne(any())).thenReturn(user);
        when(passwordEncoder.matches("wrong", user.getPassword())).thenReturn(false);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> authService.login("testuser", "wrong"));
        assertEquals("用户名或密码错误", ex.getMessage());
    }

    @Test
    void loginWithDisabledAccountShouldThrowException() {
        SysUser user = new SysUser();
        user.setStatus(0);

        when(sysUserMapper.selectOne(any())).thenReturn(user);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> authService.login("testuser", "123456"));
        assertEquals("账户已被禁用", ex.getMessage());
    }

    @Test
    void loginWithNonExistentUserShouldThrowException() {
        when(sysUserMapper.selectOne(any())).thenReturn(null);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> authService.login("nouser", "123456"));
        assertEquals("用户名或密码错误", ex.getMessage());
    }
}
