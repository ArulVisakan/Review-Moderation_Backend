package com.reviewmoderation.controller;

import com.reviewmoderation.dto.common.ApiResponse;
import com.reviewmoderation.dto.common.PageResponseDto;
import com.reviewmoderation.dto.user.CreateUserDto;
import com.reviewmoderation.dto.user.UpdateUserRequestDto;
import com.reviewmoderation.dto.user.UpdateUserRoleDto;
import com.reviewmoderation.dto.user.UpdateUserStatusDto;
import com.reviewmoderation.dto.user.UserResponseDto;
import com.reviewmoderation.mapper.DtoMapper;
import com.reviewmoderation.security.UserPrincipal;
import com.reviewmoderation.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public ApiResponse<UserResponseDto> me(@AuthenticationPrincipal UserPrincipal principal) {
        return ApiResponse.success("Current user fetched", DtoMapper.user(userService.get(principal.getId())));
    }

    @GetMapping
    @PreAuthorize("hasRole('MODERATOR')")
    public ApiResponse<PageResponseDto<UserResponseDto>> list(
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        return ApiResponse.success("Users fetched", userService.list(page, size));
    }

    @PostMapping
    @PreAuthorize("hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse<UserResponseDto>> createUser(@Valid @RequestBody CreateUserDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("User created", userService.createUser(dto)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('MODERATOR')")
    public ApiResponse<UserResponseDto> get(@PathVariable String id) {
        return ApiResponse.success("User fetched", DtoMapper.user(userService.get(id)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('MODERATOR')")
    public ApiResponse<UserResponseDto> update(
            @PathVariable String id,
            @Valid @RequestBody UpdateUserRequestDto dto) {
        return ApiResponse.success("User updated", userService.update(id, dto));
    }

    @PutMapping("/{id}/role")
    @PreAuthorize("hasRole('MODERATOR')")
    public ApiResponse<UserResponseDto> updateRole(
            @PathVariable String id,
            @Valid @RequestBody UpdateUserRoleDto dto,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ApiResponse.success("User role updated", userService.updateRole(id, dto, principal));
    }

    @PatchMapping("/{id}/active")
    @PreAuthorize("hasRole('MODERATOR')")
    public ApiResponse<UserResponseDto> setActive(
            @PathVariable String id,
            @Valid @RequestBody UpdateUserStatusDto dto,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ApiResponse.success("User status updated", userService.setActive(id, dto, principal));
    }
}
