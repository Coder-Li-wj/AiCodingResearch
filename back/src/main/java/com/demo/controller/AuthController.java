package com.demo.controller;

import com.demo.common.Result;
import com.demo.dto.LoginRequest;
import com.demo.dto.LoginResponse;
import com.demo.service.AuthService;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        try {
            LoginResponse resp = authService.login(request.getUsername(), request.getPassword());
            return Result.ok(resp);
        } catch (RuntimeException e) {
            return Result.fail(401, e.getMessage());
        }
    }

    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.okMessage("已登出");
    }
}
