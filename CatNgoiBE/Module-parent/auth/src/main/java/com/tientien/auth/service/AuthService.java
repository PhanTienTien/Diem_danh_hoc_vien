package com.tientien.auth.service;

import com.tientien.auth.dto.*;

public interface AuthService {
    
    LoginResponse login(LoginRequest request);
    
    void register(RegisterRequest request);

    RefreshTokenResponse refreshToken(String refreshToken);
    
    void logout(String accessToken);
    
    boolean isTokenBlacklisted(String token);
    
    void createUser(CreateUserRequest request);
    
    void changePassword(String username, ChangePasswordRequest request);
}
