package com.tientien.auth.service;

import com.tientien.auth.dto.*;
import com.tientien.common.response.ApiResponse;
import org.springframework.http.ResponseEntity;

public interface AuthService {
    
    ResponseEntity<ApiResponse<LoginResponse>> login(LoginRequest request);
    
    ResponseEntity<ApiResponse<String>> register(String email, String password, String username);
    
    ResponseEntity<ApiResponse<String>> verifyOtpAndCreateUser(String email, String otp);
    
    ResponseEntity<ApiResponse<String>> resendOtp(String email);
    
    ResponseEntity<ApiResponse<RefreshTokenResponse>> refreshToken(String refreshToken);
    
    ResponseEntity<ApiResponse<String>> logout(String accessToken);
    
    boolean isTokenBlacklisted(String token);
    
    ResponseEntity<ApiResponse<String>> createUser(CreateUserRequest request);
    
    ResponseEntity<ApiResponse<String>> changePassword(String username, ChangePasswordRequest request);
}
