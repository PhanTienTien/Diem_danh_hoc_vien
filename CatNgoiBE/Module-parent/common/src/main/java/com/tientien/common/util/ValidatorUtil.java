package com.tientien.common.util;

import com.tientien.common.exception.BusinessException;
import com.tientien.common.exception.ErrorCode;

import java.util.regex.Pattern;

public class ValidatorUtil {
    
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );
    
    public static void validateNotNull(Object object, String fieldName) {
        if (object == null) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, fieldName + " cannot be null");
        }
    }
    
    public static void validateNotBlank(String str, String fieldName) {
        if (str == null || str.trim().isEmpty()) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, fieldName + " cannot be blank");
        }
    }
    
    public static void validateEmail(String email) {
        if (email == null || !EMAIL_PATTERN.matcher(email).matches()) {
            throw new BusinessException(ErrorCode.INVALID_EMAIL_FORMAT);
        }
    }
    
    public static void validateMinLength(String str, int minLength, String fieldName) {
        if (str == null || str.length() < minLength) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, 
                fieldName + " must be at least " + minLength + " characters");
        }
    }
    
    public static void validateMaxLength(String str, int maxLength, String fieldName) {
        if (str != null && str.length() > maxLength) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, 
                fieldName + " must not exceed " + maxLength + " characters");
        }
    }
    
    public static void validatePositive(Number number, String fieldName) {
        if (number == null || number.doubleValue() <= 0) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, 
                fieldName + " must be positive");
        }
    }
    
    public static void validateNonNegative(Number number, String fieldName) {
        if (number == null || number.doubleValue() < 0) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, 
                fieldName + " must be non-negative");
        }
    }
    
    public static void validateRange(Number number, Number min, Number max, String fieldName) {
        if (number == null || number.doubleValue() < min.doubleValue() || 
            number.doubleValue() > max.doubleValue()) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, 
                fieldName + " must be between " + min + " and " + max);
        }
    }
    
    public static void isTrue(boolean condition, ErrorCode errorCode) {
        if (!condition) {
            throw new BusinessException(errorCode);
        }
    }
    
    public static void isTrue(boolean condition, ErrorCode errorCode, String message) {
        if (!condition) {
            throw new BusinessException(errorCode, message);
        }
    }
}
