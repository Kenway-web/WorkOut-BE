package com.workoutapp.domain.identity.service;

import com.workoutapp.common.exception.BadRequestException;
import com.workoutapp.common.exception.ResourceAlreadyExistsException;
import com.workoutapp.common.exception.ResourceNotFoundException;
import com.workoutapp.common.security.JwtTokenProvider;
import com.workoutapp.domain.identity.dto.AuthResponse;
import com.workoutapp.domain.identity.dto.LoginRequest;
import com.workoutapp.domain.identity.dto.RefreshTokenRequest;
import com.workoutapp.domain.identity.dto.SignupRequest;
import com.workoutapp.domain.identity.entity.DeviceSession;
import com.workoutapp.domain.identity.entity.RefreshToken;
import com.workoutapp.domain.identity.entity.User;
import com.workoutapp.domain.identity.repository.DeviceSessionRepository;
import com.workoutapp.domain.identity.repository.RefreshTokenRepository;
import com.workoutapp.domain.identity.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final DeviceSessionRepository deviceSessionRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;

    @Value("${workoutapp.jwt.expiration}")
    private long jwtExpiration;

    @Transactional
    public AuthResponse signup(SignupRequest request, HttpServletRequest httpRequest) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ResourceAlreadyExistsException("User", "email", request.getEmail());
        }

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(User.Role.USER);
        user.setEmailVerified(false);
        user.setEnabled(true);

        user = userRepository.save(user);

        return generateAuthResponse(user, httpRequest);
    }

    @Transactional
    public AuthResponse login(LoginRequest request, HttpServletRequest httpRequest) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadRequestException("Invalid credentials"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BadRequestException("Invalid credentials");
        }

        if (!user.getEnabled()) {
            throw new BadRequestException("Account is disabled");
        }

        return generateAuthResponse(user, httpRequest);
    }

    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(request.getRefreshToken())
                .orElseThrow(() -> new BadRequestException("Invalid refresh token"));

        if (refreshToken.isExpired()) {
            refreshTokenRepository.delete(refreshToken);
            throw new BadRequestException("Refresh token has expired");
        }

        User user = userRepository.findById(refreshToken.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", refreshToken.getUserId()));

        if (!user.getEnabled()) {
            throw new BadRequestException("Account is disabled");
        }

        // Delete old refresh token
        refreshTokenRepository.delete(refreshToken);

        // Generate new tokens
        String newAccessToken = tokenProvider.generateAccessToken(
                user.getId(), user.getEmail(), user.getRole().name());
        String newRefreshToken = tokenProvider.generateRefreshToken(user.getId());

        // Save new refresh token
        saveRefreshToken(user.getId(), newRefreshToken, null);

        return AuthResponse.builder()
                .userId(user.getId())
                .email(user.getEmail())
                .role(user.getRole().name())
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .expiresIn(jwtExpiration)
                .build();
    }

    @Transactional
    public void logout(String refreshToken) {
        refreshTokenRepository.findByToken(refreshToken)
                .ifPresent(refreshTokenRepository::delete);
    }

    private AuthResponse generateAuthResponse(User user, HttpServletRequest httpRequest) {
        String accessToken = tokenProvider.generateAccessToken(
                user.getId(), user.getEmail(), user.getRole().name());
        String refreshToken = tokenProvider.generateRefreshToken(user.getId());

        saveRefreshToken(user.getId(), refreshToken, httpRequest);
        trackDeviceSession(user.getId(), httpRequest);

        return AuthResponse.builder()
                .userId(user.getId())
                .email(user.getEmail())
                .role(user.getRole().name())
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .expiresIn(jwtExpiration)
                .build();
    }

    private void saveRefreshToken(UUID userId, String token, HttpServletRequest request) {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUserId(userId);
        refreshToken.setToken(token);
        refreshToken.setExpiresAt(Instant.now().plusMillis(tokenProvider.getRefreshExpiration()));

        if (request != null) {
            refreshToken.setDeviceInfo(request.getHeader("User-Agent"));
            refreshToken.setIpAddress(getClientIpAddress(request));
        }

        refreshTokenRepository.save(refreshToken);
    }

    private void trackDeviceSession(UUID userId, HttpServletRequest request) {
        String deviceId = request.getHeader("X-Device-Id");
        if (deviceId == null || deviceId.isEmpty()) {
            deviceId = "unknown";
        }

        deviceSessionRepository.findByUserIdAndDeviceId(userId, deviceId)
                .ifPresentOrElse(
                        session -> {
                            session.setLastActiveAt(Instant.now());
                            deviceSessionRepository.save(session);
                        },
                        () -> {
                            DeviceSession session = new DeviceSession();
                            session.setUserId(userId);
                            session.setDeviceId(deviceId);
                            session.setDeviceType(request.getHeader("User-Agent"));
                            session.setDeviceName(request.getHeader("X-Device-Name"));
                            deviceSessionRepository.save(session);
                        }
                );
    }

    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

}

