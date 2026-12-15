package com.memory.site.controller;

import com.memory.site.config.ApiException;
import com.memory.site.dto.Dtos.AuthResponse;
import com.memory.site.dto.Dtos.LoginRequest;
import com.memory.site.dto.Dtos.RegisterRequest;
import com.memory.site.dto.Dtos.UserView;
import com.memory.site.security.AuthPrincipal;
import com.memory.site.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    public UserView me(@AuthenticationPrincipal AuthPrincipal principal) {
        if (principal == null) throw new ApiException(HttpStatus.UNAUTHORIZED, "请先登录");
        return authService.toView(principal);
    }

    @PostMapping("/logout")
    public Map<String, String> logout(
            @AuthenticationPrincipal AuthPrincipal principal,
            @RequestHeader(value = "Authorization", required = false) String authorization
    ) {
        if (principal != null) {
            authService.logout(principal.token());
        } else if (authorization != null && authorization.startsWith("Bearer ")) {
            authService.logout(authorization.substring(7).trim());
        }
        return Map.of("message", "已退出登录");
    }
}
