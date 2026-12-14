package com.reviewmoderation.controller;

import com.reviewmoderation.dto.auth.AuthResponse;
import com.reviewmoderation.dto.auth.LoginRequest;
import com.reviewmoderation.dto.auth.RefreshRequest;
import com.reviewmoderation.dto.auth.RegisterRequest;
import com.reviewmoderation.dto.common.ApiResponse;
import com.reviewmoderation.dto.user.UserResponseDto;
import com.reviewmoderation.mapper.DtoMapper;
import com.reviewmoderation.security.UserPrincipal;
import com.reviewmoderation.service.AuthService;
import com.reviewmoderation.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    public AuthController(AuthService authService, UserService userService) {
        this.authService = authService;
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("User registered successfully", authService.register(request)));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Login successful", authService.login(request)));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(@Valid @RequestBody RefreshRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Tokens refreshed", authService.refresh(request.refreshToken())));
    }

    @GetMapping("/me")
    public ApiResponse<UserResponseDto> me(@AuthenticationPrincipal UserPrincipal principal) {
        return ApiResponse.success("Authenticated user fetched", DtoMapper.user(userService.get(principal.getId())));
    }
}
