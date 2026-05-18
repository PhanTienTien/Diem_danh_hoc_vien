package com.tientien.auth.service;

public interface OtpService {

    String generateOtp();

    void sendOtpForRegistration(String email, String registerData);

    void sendOtpForPendingUser(String email);

    boolean verifyOtp(String email, String otp);

    String getRegisterData(String email);

    void cleanupAfterVerification(String email);

    void resendOtp(String email);
}
