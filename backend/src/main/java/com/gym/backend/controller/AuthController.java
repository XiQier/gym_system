package com.gym.backend.controller;

import com.gym.backend.common.ApiResponse;
import com.gym.backend.dto.auth.*;
import com.gym.backend.service.AuthService;
import jakarta.validation.Valid;
import java.util.Collections;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService authService;
    private final long expiration;

    public AuthController(AuthService authService, @Value("${security.jwt.expiration}") long expiration) {
        this.authService = authService;
        this.expiration = expiration;
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.success(authService.login(request, expiration));
    }

    @PostMapping("/register")
    public ApiResponse<AuthUser> register(@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.success(authService.register(request));
    }

    @PostMapping("/password/code")
    public ApiResponse<Map<String, Integer>> sendResetCode(@Valid @RequestBody SendResetCodeRequest request) {
        int cooldown = authService.sendResetCode(request.getPhone());
        return ApiResponse.success(Collections.singletonMap("cooldown", cooldown));
    }

    @PutMapping("/password/reset")
    public ApiResponse<Boolean> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        boolean success = authService.resetPassword(request.getPhone(), request.getNewPassword(), request.getConfirmPassword());
        return ApiResponse.success(success);
    }
}
