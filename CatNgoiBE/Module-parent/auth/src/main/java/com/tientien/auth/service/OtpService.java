package com.tientien.auth.service;

import com.tientien.auth.entity.User;

public interface OtpService {
    
    String generateOtp();
    
    void sendOtpForRegistration(String email, String registerData);
    
    String sendOtpForRegistrationWithDb(String email, Long userId);
    
    boolean verifyOtp(String email, String otp);
    
    void verifyOtpFromDb(User user, String otp);
    
    String getRegisterData(String email);
    
    void cleanupAfterVerification(String email);
    
    void resendOtp(String email);
}
