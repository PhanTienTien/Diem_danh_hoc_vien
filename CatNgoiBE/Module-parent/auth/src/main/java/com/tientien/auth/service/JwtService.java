package com.tientien.auth.service;

import java.util.Date;

public interface JwtService {
    
    String generateAccessToken(String username, String role);
    
    String generateRefreshToken(String username);
    
    String extractUsername(String token);
    
    String extractRole(String token);
    
    Date extractExpiration(String token);
    
    boolean isTokenExpired(String token);
    
    boolean isTokenValid(String token);
    
    long getAccessTokenExpiration();
    
    long getRefreshTokenExpiration();
}
