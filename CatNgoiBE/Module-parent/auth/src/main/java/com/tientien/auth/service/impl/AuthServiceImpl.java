package com.tientien.auth.service.impl;

import com.tientien.auth.dto.*;
import com.tientien.auth.entity.User;
import com.tientien.auth.repository.UserRepository;
import com.tientien.auth.service.AuthService;
import com.tientien.auth.service.JwtService;
import com.tientien.auth.service.OtpService;
import com.tientien.common.enums.Role;
import com.tientien.common.enums.UserStatus;
import com.tientien.common.exception.BusinessException;
import com.tientien.common.exception.ErrorCode;
import com.tientien.core.service.RedisService;
import com.tientien.core.service.RateLimitService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final OtpService otpService;
    private final RedisService redisService;
    private final RateLimitService rateLimitService;
    
    private static final String BLACKLIST_PREFIX = "blacklist:";
    private static final String REFRESH_TOKEN_PREFIX = "refresh_token:";
    
    @Override
    @Transactional(noRollbackFor = BusinessException.class)
    public LoginResponse login(LoginRequest request) {
        rateLimitService.checkLoginRateLimit(request.getUsername());
        
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        
        if (user.getStatus() == UserStatus.LOCKED) {
            throw new BusinessException(ErrorCode.USER_LOCKED);
        }
        
        if (user.getStatus() == UserStatus.DISABLED) {
            throw new BusinessException(ErrorCode.USER_DISABLED);
        }
        
        if (user.getStatus() == UserStatus.PENDING_VERIFICATION) {
            throw new BusinessException(ErrorCode.EMAIL_NOT_VERIFIED);
        }
        
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            userRepository.incrementFailedAttempts(user.getId());
            rateLimitService.recordFailedLogin(request.getUsername());
            
            if (user.getFailedLoginAttempts() != null && user.getFailedLoginAttempts() >= 4) {
                userRepository.lockUser(user.getId());
                throw new BusinessException(ErrorCode.USER_LOCKED);
            }
            
            throw new BusinessException(ErrorCode.INVALID_CREDENTIALS);
        }
        
        userRepository.resetFailedAttempts(user.getId());
        rateLimitService.recordSuccessfulLogin(request.getUsername());
        
        String accessToken = jwtService.generateAccessToken(user.getUsername(), user.getRole().name());
        String refreshToken = jwtService.generateRefreshToken(user.getUsername());
        
        redisService.set(REFRESH_TOKEN_PREFIX + user.getUsername(), refreshToken,
                        jwtService.getRefreshTokenExpiration(), TimeUnit.SECONDS);
        
        log.info("User logged in successfully: {}", user.getUsername());
        
        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtService.getAccessTokenExpiration())
                .role(user.getRole().name())
                .glvPosition(user.getGlvPosition() != null ? user.getGlvPosition().name() : null)
                .build();
    }
    
    @Override
    @Transactional
    public void register(com.tientien.auth.dto.RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException(ErrorCode.EMAIL_ALREADY_EXISTS);
        }

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException(ErrorCode.USERNAME_ALREADY_EXISTS);
        }

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .fullName(request.getFullName())
                .phoneNumber(request.getPhoneNumber())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.CUSTOMER)
                .status(UserStatus.PENDING_VERIFICATION)
                .emailVerified(false)
                .build();

        userRepository.save(user);
        otpService.sendOtpForRegistration(request.getEmail(), String.valueOf(user.getId()));

        log.info("Registration initiated for email: {}", request.getEmail());
    }
    
    @Override
    @Transactional
    public void verifyOtpAndCreateUser(String email, String otp) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        
        otpService.verifyOtp(email, otp);
        
        user.setStatus(UserStatus.ACTIVE);
        user.setEmailVerified(true);
        user.setOtpSecret(null);
        user.setOtpExpiresAt(null);
        userRepository.save(user);
        
        otpService.cleanupAfterVerification(email);
        
        log.info("User activated successfully: {}", user.getUsername());
    }
    
    @Override
    public void resendOtp(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        
        if (user.getStatus() != UserStatus.PENDING_VERIFICATION) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST);
        }
        
        otpService.sendOtpForRegistration(email, String.valueOf(user.getId()));
        
        log.info("OTP resent to email: {}", email);
    }
    
    @Override
    public RefreshTokenResponse refreshToken(String refreshToken) {
        if (!jwtService.isTokenValid(refreshToken)) {
            throw new BusinessException(ErrorCode.INVALID_TOKEN);
        }
        
        String username = jwtService.extractUsername(refreshToken);
        String storedRefreshToken = (String) redisService.get(REFRESH_TOKEN_PREFIX + username);
        
        if (storedRefreshToken == null || !storedRefreshToken.equals(refreshToken)) {
            throw new BusinessException(ErrorCode.INVALID_TOKEN);
        }
        
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new BusinessException(ErrorCode.USER_LOCKED);
        }
        
        String newAccessToken = jwtService.generateAccessToken(username, user.getRole().name());
        String newRefreshToken = jwtService.generateRefreshToken(username);

        redisService.set(REFRESH_TOKEN_PREFIX + username, newRefreshToken,
                jwtService.getRefreshTokenExpiration(), TimeUnit.SECONDS);

        log.info("Token refreshed for user: {}", username);

        return RefreshTokenResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtService.getAccessTokenExpiration())
                .build();
    }
    
    @Override
    public void logout(String accessToken) {
        String username = jwtService.extractUsername(accessToken);
        long remainingTime = jwtService.extractExpiration(accessToken).getTime() - System.currentTimeMillis();
        
        if (remainingTime > 0) {
            redisService.set(BLACKLIST_PREFIX + accessToken, "true", remainingTime, TimeUnit.MILLISECONDS);
        }
        
        redisService.delete(REFRESH_TOKEN_PREFIX + username);
        
        log.info("User logged out: {}", username);
    }
    
    @Override
    public boolean isTokenBlacklisted(String token) {
        return redisService.exists(BLACKLIST_PREFIX + token);
    }
    
    @Override
    @Transactional
    public void createUser(CreateUserRequest request) {
        log.info("Creating user with request: username={}, email={}, role={}",
                request.getUsername(), request.getEmail(), request.getRole());

        if (userRepository.existsByEmail(request.getEmail())) {
            log.warn("Email already exists: {}", request.getEmail());
            throw new BusinessException(ErrorCode.EMAIL_ALREADY_EXISTS);
        }

        if (userRepository.existsByUsername(request.getUsername())) {
            log.warn("Username already exists: {}", request.getUsername());
            throw new BusinessException(ErrorCode.USERNAME_ALREADY_EXISTS);
        }

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .status(UserStatus.ACTIVE)
                .build();

        userRepository.save(user);

        log.info("User created by admin: {}", request.getUsername());
    }
    
    @Override
    @Transactional
    public void changePassword(String username, ChangePasswordRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new BusinessException(ErrorCode.INVALID_CREDENTIALS);
        }
        
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        
        log.info("Password changed for user: {}", username);
    }
}
