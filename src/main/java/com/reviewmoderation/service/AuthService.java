package com.reviewmoderation.service;

import com.reviewmoderation.dto.auth.AuthResponse;
import com.reviewmoderation.dto.auth.LoginRequest;
import com.reviewmoderation.dto.auth.RegisterRequest;
import com.reviewmoderation.exception.ConflictException;
import com.reviewmoderation.mapper.DtoMapper;
import com.reviewmoderation.model.User;
import com.reviewmoderation.model.UserRole;
import com.reviewmoderation.repository.UserRepository;
import com.reviewmoderation.security.CustomUserDetailsService;
import com.reviewmoderation.security.JwtService;
import com.reviewmoderation.security.UserPrincipal;
import io.jsonwebtoken.JwtException;
import java.time.Instant;
import java.util.Locale;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            CustomUserDetailsService userDetailsService,
            JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtService = jwtService;
    }

    /** Self-registration always creates an active USER account. */
    public AuthResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("Email is already registered");
        }

        User user = new User(
                request.name().trim(),
                email,
                passwordEncoder.encode(request.password()),
                UserRole.USER);

        try {
            user = userRepository.save(user);
        } catch (DuplicateKeyException ex) {
            throw new ConflictException("Email is already registered");
        }

        return createAuthResponse(new UserPrincipal(user));
    }

    public AuthResponse login(LoginRequest request) {
        String email = normalizeEmail(request.email());
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, request.password()));

        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        User user = principal.getUser();
        user.setLastLoginAt(Instant.now());
        user = userRepository.save(user);

        return createAuthResponse(new UserPrincipal(user));
    }

    public AuthResponse refresh(String refreshToken) {
        try {
            String email = jwtService.extractEmail(refreshToken);
            UserPrincipal principal = userDetailsService.loadPrincipalByEmail(email);
            if (!principal.isEnabled()) {
                throw new DisabledException("User account is inactive");
            }
            if (!jwtService.isTokenValid(refreshToken, principal, JwtService.TYPE_REFRESH)) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid refresh token");
            }
            return createAuthResponse(principal);
        } catch (JwtException | IllegalArgumentException | UsernameNotFoundException ex) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid or expired refresh token");
        }
    }

    private AuthResponse createAuthResponse(UserPrincipal principal) {
        return new AuthResponse(
                jwtService.generateAccessToken(principal),
                jwtService.generateRefreshToken(principal),
                "Bearer",
                jwtService.getAccessExpirationSeconds(),
                DtoMapper.user(principal.getUser()));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
