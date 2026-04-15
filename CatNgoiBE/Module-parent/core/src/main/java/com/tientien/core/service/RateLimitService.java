package com.tientien.core.service;

import com.tientien.common.exception.BusinessException;
import com.tientien.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class RateLimitService {
    
    private final RedisService redisService;
    
    private static final String LOGIN_PREFIX = "login_rate:";
    private static final String OTP_PREFIX = "otp_rate:";
    private static final String GENERAL_PREFIX = "rate_limit:";
    
    private static final int MAX_LOGIN_ATTEMPTS = 5;
    private static final int LOGIN_ATTEMPTS_WINDOW_HOURS = 1;
    private static final int OTP_REQUEST_LIMIT = 3;
    private static final int OTP_COOLDOWN_SECONDS = 60;
    
    public void recordFailedLogin(String username) {
        String key = LOGIN_PREFIX + username;
        redisService.increment(key);
        redisService.expire(key, LOGIN_ATTEMPTS_WINDOW_HOURS, TimeUnit.HOURS);
        
        String attemptsKey = LOGIN_PREFIX + username + ":attempts";
        redisService.increment(attemptsKey);
        redisService.expire(attemptsKey, LOGIN_ATTEMPTS_WINDOW_HOURS, TimeUnit.HOURS);
        
        log.warn("Failed login recorded for user: {}", username);
    }
    
    public void recordSuccessfulLogin(String username) {
        String key = LOGIN_PREFIX + username + ":attempts";
        redisService.delete(key);
        log.info("Successful login recorded for user: {}", username);
    }
    
    public boolean isLoginBlocked(String username) {
        String key = LOGIN_PREFIX + username + ":attempts";
        Object attempts = redisService.get(key);
        
        if (attempts != null) {
            try {
                int attemptCount = Integer.parseInt(attempts.toString());
                boolean blocked = attemptCount >= MAX_LOGIN_ATTEMPTS;
                log.debug("Login status for user {}: attempts={}, blocked={}", username, attemptCount, blocked);
                return blocked;
            } catch (NumberFormatException e) {
                log.error("Error parsing login attempts for user {}: {}", username, e.getMessage());
            }
        }
        
        return false;
    }
    
    public boolean isOtpRequestAllowed(String email) {
        String key = OTP_PREFIX + email + ":cooldown";
        
        if (redisService.exists(key)) {
            log.debug("OTP request blocked for email {}: cooldown active", email);
            return false;
        }
        
        String countKey = OTP_PREFIX + email + ":count";
        Object count = redisService.get(countKey);
        
        if (count != null) {
            try {
                int requestCount = Integer.parseInt(count.toString());
                if (requestCount >= OTP_REQUEST_LIMIT) {
                    log.debug("OTP request blocked for email {}: limit exceeded", email);
                    return false;
                }
            } catch (NumberFormatException e) {
                log.error("Error parsing OTP count for email {}: {}", email, e.getMessage());
            }
        }
        
        return true;
    }
    
    public void recordOtpRequest(String email) {
        String cooldownKey = OTP_PREFIX + email + ":cooldown";
        String countKey = OTP_PREFIX + email + ":count";
        
        redisService.set(cooldownKey, "1", OTP_COOLDOWN_SECONDS, TimeUnit.SECONDS);
        
        Object currentCount = redisService.get(countKey);
        if (currentCount != null) {
            try {
                int count = Integer.parseInt(currentCount.toString());
                redisService.set(countKey, String.valueOf(count + 1), 1, TimeUnit.HOURS);
            } catch (NumberFormatException e) {
                redisService.set(countKey, "1", 1, TimeUnit.HOURS);
            }
        } else {
            redisService.set(countKey, "1", 1, TimeUnit.HOURS);
        }
        
        log.info("OTP request recorded for email: {}", email);
    }
    
    public boolean isAllowed(String identifier, int maxRequests, long windowMinutes) {
        String key = GENERAL_PREFIX + identifier;
        Object count = redisService.get(key);
        
        if (count == null) {
            redisService.set(key, "1", windowMinutes, TimeUnit.MINUTES);
            return true;
        }
        
        try {
            int currentCount = Integer.parseInt(count.toString());
            if (currentCount >= maxRequests) {
                log.debug("Rate limit exceeded for identifier: {}", identifier);
                return false;
            }
            
            redisService.increment(key);
            return true;
        } catch (NumberFormatException e) {
            log.error("Error parsing rate limit count for identifier {}: {}", identifier, e.getMessage());
            redisService.set(key, "1", windowMinutes, TimeUnit.MINUTES);
            return true;
        }
    }
    
    public void checkLoginRateLimit(String username) {
        if (isLoginBlocked(username)) {
            throw new BusinessException(ErrorCode.LOGIN_ATTEMPTS_EXCEEDED);
        }
    }
    
    public void checkOtpRateLimit(String email) {
        if (!isOtpRequestAllowed(email)) {
            throw new BusinessException(ErrorCode.OTP_RATE_LIMIT_EXCEEDED);
        }
    }
    
    public void checkGeneralRateLimit(String identifier, int maxRequests, long windowMinutes) {
        if (!isAllowed(identifier, maxRequests, windowMinutes)) {
            throw new BusinessException(ErrorCode.RATE_LIMIT_EXCEEDED);
        }
    }
}
