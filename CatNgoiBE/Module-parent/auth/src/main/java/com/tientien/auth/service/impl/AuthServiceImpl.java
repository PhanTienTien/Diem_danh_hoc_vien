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
import com.tientien.common.response.ApiResponse;
import com.tientien.core.service.RedisService;
import com.tientien.core.service.RateLimitService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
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
    private static final String TEMP_ENCRYPTION_KEY = "temp-reg-key-2024";
    
    private String encryptPassword(String password) {
        try {
            javax.crypto.Cipher cipher = javax.crypto.Cipher.getInstance("AES");
            byte[] keyBytes = TEMP_ENCRYPTION_KEY.getBytes(java.nio.charset.StandardCharsets.UTF_8);
            java.security.Key key = new javax.crypto.spec.SecretKeySpec(keyBytes, "AES");
            cipher.init(javax.crypto.Cipher.ENCRYPT_MODE, key);
            byte[] encrypted = cipher.doFinal(password.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return java.util.Base64.getEncoder().encodeToString(encrypted);
        } catch (Exception e) {
            log.error("Error encrypting password: {}", e.getMessage());
            throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
    }
    
    private String decryptPassword(String encryptedPassword) {
        try {
            javax.crypto.Cipher cipher = javax.crypto.Cipher.getInstance("AES");
            byte[] keyBytes = TEMP_ENCRYPTION_KEY.getBytes(java.nio.charset.StandardCharsets.UTF_8);
            java.security.Key key = new javax.crypto.spec.SecretKeySpec(keyBytes, "AES");
            cipher.init(javax.crypto.Cipher.DECRYPT_MODE, key);
            byte[] decrypted = cipher.doFinal(java.util.Base64.getDecoder().decode(encryptedPassword));
            return new String(decrypted, java.nio.charset.StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("Error decrypting password: {}", e.getMessage());
            throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
    }
    
    @Override
    @Transactional
    public ResponseEntity<ApiResponse<LoginResponse>> login(LoginRequest request) {
        try {
            rateLimitService.checkLoginRateLimit(request.getUsername());
            
            User user = userRepository.findByUsername(request.getUsername())
                    .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
            
            if (user.getStatus() == UserStatus.LOCKED) {
                throw new BusinessException(ErrorCode.USER_LOCKED);
            }
            
            if (user.getStatus() == UserStatus.DISABLED) {
                throw new BusinessException(ErrorCode.USER_DISABLED);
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
            
            LoginResponse response = LoginResponse.builder()
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .tokenType("Bearer")
                    .expiresIn(jwtService.getAccessTokenExpiration())
                    .role(user.getRole().name())
                    .build();
            
            log.info("User logged in successfully: {}", user.getUsername());
            
            return ResponseEntity.ok()
                    .body(ApiResponse.success("Login successful", response));
                    
        } catch (BusinessException e) {
            log.error("Business error during login: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage(), e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error during login: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Login failed"));
        }
    }
    
    @Override
    @Transactional
    public ResponseEntity<ApiResponse<String>> register(String email, String password, String username) {
        try {
            if (userRepository.existsByEmail(email)) {
                throw new BusinessException(ErrorCode.EMAIL_ALREADY_EXISTS);
            }
            
            if (userRepository.existsByUsername(username)) {
                throw new BusinessException(ErrorCode.USERNAME_ALREADY_EXISTS);
            }
            
            String encryptedPassword = encryptPassword(password);
            String registerData = String.format("%s|%s|%s", email, encryptedPassword, username);
            otpService.sendOtpForRegistration(email, registerData);
            
            log.info("Registration initiated for email: {}", email);
            
            return ResponseEntity.ok()
                    .body(ApiResponse.success("OTP sent to your email for verification", "OTP sent"));
                    
        } catch (BusinessException e) {
            log.error("Business error during registration: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage(), e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error during registration: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Registration failed"));
        }
    }
    
    @Override
    @Transactional
    public ResponseEntity<ApiResponse<String>> verifyOtpAndCreateUser(String email, String otp) {
        try {
            otpService.verifyOtp(email, otp);
            
            String registerData = otpService.getRegisterData(email);
            String[] parts = registerData.split("\\|");
            
            if (parts.length != 3) {
                throw new BusinessException(ErrorCode.INVALID_REQUEST);
            }
            
            String emailFromData = parts[0];
            String encryptedPassword = parts[1];
            String password = decryptPassword(encryptedPassword);
            String username = parts[2];
            
            if (!email.equals(emailFromData)) {
                throw new BusinessException(ErrorCode.INVALID_REQUEST);
            }
            
            User user = User.builder()
                    .username(username)
                    .email(email)
                    .password(passwordEncoder.encode(password))
                    .role(Role.USER)
                    .status(UserStatus.ACTIVE)
                    .build();
            
            userRepository.save(user);
            otpService.cleanupAfterVerification(email);
            
            log.info("User created successfully: {}", username);
            
            return ResponseEntity.ok()
                    .body(ApiResponse.success("Account created successfully", "Account created"));
                    
        } catch (BusinessException e) {
            log.error("Business error during OTP verification: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage(), e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error during OTP verification: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "OTP verification failed"));
        }
    }
    
    @Override
    public ResponseEntity<ApiResponse<String>> resendOtp(String email) {
        try {
            otpService.resendOtp(email);
            log.info("OTP resent to email: {}", email);
            
            return ResponseEntity.ok()
                    .body(ApiResponse.success("OTP resent to your email", "OTP resent"));
                    
        } catch (BusinessException e) {
            log.error("Business error while resending OTP: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage(), e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error while resending OTP: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to resend OTP"));
        }
    }
    
    @Override
    public ResponseEntity<ApiResponse<RefreshTokenResponse>> refreshToken(String refreshToken) {
        try {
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
            
            RefreshTokenResponse response = RefreshTokenResponse.builder()
                    .accessToken(newAccessToken)
                    .tokenType("Bearer")
                    .expiresIn(jwtService.getAccessTokenExpiration())
                    .build();
            
            log.info("Token refreshed for user: {}", username);
            
            return ResponseEntity.ok()
                    .body(ApiResponse.success("Token refreshed successfully", response));
                    
        } catch (BusinessException e) {
            log.error("Business error while refreshing token: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage(), e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error while refreshing token: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Token refresh failed"));
        }
    }
    
    @Override
    public ResponseEntity<ApiResponse<String>> logout(String accessToken) {
        try {
            String username = jwtService.extractUsername(accessToken);
            long remainingTime = jwtService.extractExpiration(accessToken).getTime() - System.currentTimeMillis();
            
            if (remainingTime > 0) {
                redisService.set(BLACKLIST_PREFIX + accessToken, "true", remainingTime, TimeUnit.MILLISECONDS);
            }
            
            redisService.delete(REFRESH_TOKEN_PREFIX + username);
            
            log.info("User logged out: {}", username);
            
            return ResponseEntity.ok()
                    .body(ApiResponse.success("Logout successful", "Logged out"));
                    
        } catch (Exception e) {
            log.error("Error during logout: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Logout failed"));
        }
    }
    
    @Override
    public boolean isTokenBlacklisted(String token) {
        return redisService.exists(BLACKLIST_PREFIX + token);
    }
    
    @Override
    @Transactional
    public ResponseEntity<ApiResponse<String>> createUser(CreateUserRequest request) {
        try {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new BusinessException(ErrorCode.EMAIL_ALREADY_EXISTS);
            }
            
            if (userRepository.existsByUsername(request.getUsername())) {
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
            
            return ResponseEntity.ok()
                    .body(ApiResponse.success("User created successfully", "User created"));
                    
        } catch (BusinessException e) {
            log.error("Business error while creating user: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage(), e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error while creating user: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "User creation failed"));
        }
    }
    
    @Override
    @Transactional
    public ResponseEntity<ApiResponse<String>> changePassword(String username, ChangePasswordRequest request) {
        try {
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
            
            if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
                throw new BusinessException(ErrorCode.INVALID_CREDENTIALS);
            }
            
            user.setPassword(passwordEncoder.encode(request.getNewPassword()));
            userRepository.save(user);
            
            log.info("Password changed for user: {}", username);
            
            return ResponseEntity.ok()
                    .body(ApiResponse.success("Password changed successfully", "Password changed"));
                    
        } catch (BusinessException e) {
            log.error("Business error while changing password: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage(), e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error while changing password: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Password change failed"));
        }
    }
}
