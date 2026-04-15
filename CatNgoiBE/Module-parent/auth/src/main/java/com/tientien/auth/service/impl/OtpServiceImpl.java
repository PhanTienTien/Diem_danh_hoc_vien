package com.tientien.auth.service.impl;

import com.tientien.auth.entity.User;
import com.tientien.auth.repository.UserRepository;
import com.tientien.auth.service.OtpService;
import com.tientien.common.exception.BusinessException;
import com.tientien.common.exception.ErrorCode;
import com.tientien.core.service.RedisService;
import com.tientien.core.service.RateLimitService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class OtpServiceImpl implements OtpService {
    
    private final RedisService redisService;
    private final RateLimitService rateLimitService;
    private final JavaMailSender mailSender;
    private final UserRepository userRepository;
    
    @Value("${otp.ttl:300}")
    private int otpTtlSeconds;
    
    @Value("${otp.length:6}")
    private int otpLength;
    
    @Value("${spring.mail.username}")
    private String fromEmail;
    
    private static final String OTP_PREFIX = "otp:";
    private static final String REGISTER_PREFIX = "register:";
    
    @Override
    public String generateOtp() {
        SecureRandom random = new SecureRandom();
        StringBuilder otp = new StringBuilder();
        
        for (int i = 0; i < otpLength; i++) {
            otp.append(random.nextInt(10));
        }
        
        return otp.toString();
    }
    
    @Override
    public void sendOtpForRegistration(String email, String registerData) {
        rateLimitService.checkOtpRateLimit(email);
        
        String otp = generateOtp();
        String otpKey = OTP_PREFIX + email;
        String registerKey = REGISTER_PREFIX + email;
        
        redisService.set(otpKey, otp, otpTtlSeconds, TimeUnit.SECONDS);
        redisService.set(registerKey, registerData, otpTtlSeconds, TimeUnit.SECONDS);
        
        sendOtpEmail(email, otp);
        rateLimitService.recordOtpRequest(email);
        
        log.info("OTP sent for registration to email: {}", email);
    }
    
    @Override
    public boolean verifyOtp(String email, String otp) {
        String otpKey = OTP_PREFIX + email;
        String storedOtp = (String) redisService.get(otpKey);
        
        if (storedOtp == null) {
            throw new BusinessException(ErrorCode.OTP_EXPIRED);
        }
        
        if (!storedOtp.equals(otp)) {
            throw new BusinessException(ErrorCode.OTP_INVALID);
        }
        
        return true;
    }
    
    @Override
    public String getRegisterData(String email) {
        String registerKey = REGISTER_PREFIX + email;
        String data = (String) redisService.get(registerKey);
        
        if (data == null) {
            throw new BusinessException(ErrorCode.OTP_EXPIRED);
        }
        
        return data;
    }
    
    @Override
    public void cleanupAfterVerification(String email) {
        String otpKey = OTP_PREFIX + email;
        String registerKey = REGISTER_PREFIX + email;
        
        redisService.delete(otpKey);
        redisService.delete(registerKey);
        
        log.info("Cleaned up OTP and register data for email: {}", email);
    }
    
    private void sendOtpEmail(String toEmail, String otp) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("Xác thực đăng ký tài khoản - Mã OTP");
            message.setText("Mã OTP của bạn là: " + otp + "\n\n" +
                          "Mã này có hiệu lực trong " + (otpTtlSeconds / 60) + " phút.\n" +
                          "Vui lòng không chia sẻ mã này với người khác.");
            
            mailSender.send(message);
            log.info("OTP email sent successfully to: {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send OTP email to {}: {}", toEmail, e.getMessage());
            throw new BusinessException(ErrorCode.OTP_SEND_FAILED);
        }
    }
    
    @Override
    public void resendOtp(String email) {
        rateLimitService.checkOtpRateLimit(email);
        
        String registerKey = REGISTER_PREFIX + email;
        String registerData = (String) redisService.get(registerKey);
        
        if (registerData == null) {
            throw new BusinessException(ErrorCode.OTP_EXPIRED);
        }
        
        sendOtpForRegistration(email, registerData);
        log.info("OTP resent to email: {}", email);
    }
    
    @Override
    @Transactional
    public String sendOtpForRegistrationWithDb(String email, Long userId) {
        rateLimitService.checkOtpRateLimit(email);
        
        String otp = generateOtp();
        LocalDateTime expiresAt = LocalDateTime.now().plusSeconds(otpTtlSeconds);
        
        // Store OTP in DB for testing access
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        user.setOtpSecret(otp);
        user.setOtpExpiresAt(expiresAt);
        userRepository.save(user);
        
        // Also store in Redis for faster lookup
        String otpKey = OTP_PREFIX + email;
        redisService.set(otpKey, otp, otpTtlSeconds, TimeUnit.SECONDS);
        
        // Try to send email but don't fail if email fails
        try {
            sendOtpEmail(email, otp);
        } catch (Exception e) {
            log.warn("Failed to send OTP email to {}: {}. OTP is still saved in DB for testing.", email, e.getMessage());
        }
        
        rateLimitService.recordOtpRequest(email);
        
        log.info("OTP generated for email: {}, check DB users table (column otp_secret) for OTP", email);
        return otp;
    }
    
    @Override
    public void verifyOtpFromDb(User user, String otp) {
        // Check if OTP exists
        if (user.getOtpSecret() == null) {
            throw new BusinessException(ErrorCode.OTP_EXPIRED);
        }
        
        // Check if OTP expired
        if (user.getOtpExpiresAt() != null && user.getOtpExpiresAt().isBefore(LocalDateTime.now())) {
            throw new BusinessException(ErrorCode.OTP_EXPIRED);
        }
        
        // Verify OTP
        if (!user.getOtpSecret().equals(otp)) {
            throw new BusinessException(ErrorCode.OTP_INVALID);
        }
        
        log.info("OTP verified successfully for user: {}", user.getUsername());
    }
}
