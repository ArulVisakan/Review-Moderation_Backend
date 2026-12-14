package com.reviewmoderation.service;

import com.reviewmoderation.dto.common.PageResponseDto;
import com.reviewmoderation.dto.user.CreateUserDto;
import com.reviewmoderation.dto.user.UpdateUserRequestDto;
import com.reviewmoderation.dto.user.UpdateUserRoleDto;
import com.reviewmoderation.dto.user.UpdateUserStatusDto;
import com.reviewmoderation.dto.user.UserResponseDto;
import com.reviewmoderation.exception.BadRequestException;
import com.reviewmoderation.exception.ConflictException;
import com.reviewmoderation.exception.ResourceNotFoundException;
import com.reviewmoderation.mapper.DtoMapper;
import com.reviewmoderation.model.User;
import com.reviewmoderation.model.UserRole;
import com.reviewmoderation.repository.UserRepository;
import com.reviewmoderation.security.UserPrincipal;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User get(String id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public PageResponseDto<UserResponseDto> list(Integer page, Integer size) {
        int p = Math.max(0, page == null ? 0 : page);
        int n = Math.min(100, Math.max(1, size == null ? 20 : size));

        List<UserResponseDto> all = userRepository.findAll().stream()
                .sorted(Comparator.comparing(User::getName, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .map(DtoMapper::user)
                .toList();

        int from = Math.min(p * n, all.size());
        int to = Math.min(from + n, all.size());
        int totalPages = (int) Math.ceil((double) all.size() / n);
        return new PageResponseDto<>(all.subList(from, to), p, n, all.size(), totalPages,
                p >= Math.max(0, totalPages - 1));
    }

    public UserResponseDto createUser(CreateUserDto dto) {
        String email = dto.email().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("Email is already registered");
        }
        User user = new User(
                dto.name().trim(),
                email,
                passwordEncoder.encode(dto.password()),
                dto.role());
        try {
            return DtoMapper.user(userRepository.save(user));
        } catch (DuplicateKeyException ex) {
            throw new ConflictException("Email is already registered");
        }
    }

    public UserResponseDto update(String id, UpdateUserRequestDto dto) {
        User user = get(id);
        String email = dto.email().trim().toLowerCase(Locale.ROOT);
        userRepository.findByEmailIgnoreCase(email)
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new ConflictException("Email is already in use");
                });
        user.setName(dto.name().trim());
        user.setEmail(email);
        touch(user);
        return DtoMapper.user(userRepository.save(user));
    }

    public UserResponseDto updateRole(String id, UpdateUserRoleDto dto, UserPrincipal caller) {
        User user = get(id);
        if (user.getId().equals(caller.getId()) && dto.role() != UserRole.MODERATOR) {
            throw new BadRequestException("You cannot remove the MODERATOR role from your own account");
        }
        user.setRole(dto.role());
        touch(user);
        return DtoMapper.user(userRepository.save(user));
    }

    public UserResponseDto setActive(String id, UpdateUserStatusDto dto, UserPrincipal caller) {
        User user = get(id);
        if (user.getId().equals(caller.getId()) && Boolean.FALSE.equals(dto.active())) {
            throw new BadRequestException("You cannot deactivate your own account");
        }
        user.setActive(dto.active());
        touch(user);
        return DtoMapper.user(userRepository.save(user));
    }

    private void touch(User user) {
        user.setUpdatedAt(Instant.now());
        user.setVersion(Objects.requireNonNullElse(user.getVersion(), 0L) + 1);
    }
}
