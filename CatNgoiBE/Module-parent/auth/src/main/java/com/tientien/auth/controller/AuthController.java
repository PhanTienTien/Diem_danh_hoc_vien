package com.tientien.auth.controller;

import com.tientien.auth.dto.*;
import com.tientien.auth.service.AuthService;
import com.tientien.auth.service.JwtService;
import com.tientien.common.response.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    
    private final AuthService authService;
    private final JwtService jwtService;
    
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }
    
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<String>> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request.getEmail(), request.getPassword(), request.getUsername());
        return ResponseEntity.ok(ApiResponse.success("OTP sent to your email for verification.", "OTP sent"));
    }
    
    @PostMapping("/verify-otp")
    public ResponseEntity<ApiResponse<String>> verifyOtp(@Valid @RequestBody OtpRequest request) {
        authService.verifyOtpAndCreateUser(request.getEmail(), request.getOtp());
        return ResponseEntity.ok(ApiResponse.success("Account activated successfully", "Account activated"));
    }
    
    @PostMapping("/resend-otp")
    public ResponseEntity<ApiResponse<String>> resendOtp(@RequestParam String email) {
        authService.resendOtp(email);
        return ResponseEntity.ok(ApiResponse.success("OTP sent to your email for verification.", "OTP resent"));
    }
    
    @PostMapping("/refresh-token")
    public ResponseEntity<ApiResponse<RefreshTokenResponse>> refreshToken(@RequestBody RefreshTokenRequest request) {
        RefreshTokenResponse response = authService.refreshToken(request.getRefreshToken());
        return ResponseEntity.ok(ApiResponse.success("Token refreshed successfully", response));
    }
    
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<String>> logout(HttpServletRequest request) {
        String token = extractTokenFromRequest(request);
        authService.logout(token);
        return ResponseEntity.ok(ApiResponse.success("Logout successful", "Logged out"));
    }
    
    @PostMapping("/create-user")
    public ResponseEntity<ApiResponse<String>> createUser(@Valid @RequestBody CreateUserRequest request) {
        authService.createUser(request);
        return ResponseEntity.ok(ApiResponse.success("User created successfully", "User created"));
    }
    
    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse<String>> changePassword(@Valid @RequestBody ChangePasswordRequest request,
                                                              HttpServletRequest httpRequest) {
        String token = extractTokenFromRequest(httpRequest);
        String username = extractUsernameFromToken(token);
        authService.changePassword(username, request);
        return ResponseEntity.ok(ApiResponse.success("Password changed successfully", "Password changed"));
    }
    
    private String extractTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        throw new RuntimeException("JWT token not found");
    }
    
    private String extractUsernameFromToken(String token) {
        return jwtService.extractUsername(token);
    }
}
