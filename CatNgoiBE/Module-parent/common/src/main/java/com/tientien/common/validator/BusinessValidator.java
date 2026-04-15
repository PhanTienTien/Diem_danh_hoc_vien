package com.tientien.common.validator;

import com.tientien.common.exception.BusinessException;
import com.tientien.common.exception.ErrorCode;
import lombok.extern.slf4j.Slf4j;

import java.util.Collection;
import java.util.Objects;
import java.util.function.Supplier;

@Slf4j
public class BusinessValidator {
    
    public static void isTrue(boolean condition, ErrorCode errorCode, String message) {
        if (!condition) {
            throw new BusinessException(errorCode, message);
        }
    }
    
    public static void isFalse(boolean condition, ErrorCode errorCode, String message) {
        if (condition) {
            throw new BusinessException(errorCode, message);
        }
    }
    
    public static void notNull(Object object, ErrorCode errorCode, String message) {
        if (object == null) {
            throw new BusinessException(errorCode, message);
        }
    }
    
    public static void isNull(Object object, ErrorCode errorCode, String message) {
        if (object != null) {
            throw new BusinessException(errorCode, message);
        }
    }
    
    public static void notEmpty(String string, ErrorCode errorCode, String message) {
        if (string == null || string.trim().isEmpty()) {
            throw new BusinessException(errorCode, message);
        }
    }
    
    public static void notEmpty(Collection<?> collection, ErrorCode errorCode, String message) {
        if (collection == null || collection.isEmpty()) {
            throw new BusinessException(errorCode, message);
        }
    }
    
    public static void hasLength(String string, int minLength, ErrorCode errorCode, String message) {
        notEmpty(string, errorCode, message);
        if (string.length() < minLength) {
            throw new BusinessException(errorCode, message);
        }
    }
    
    public static void hasMaxLength(String string, int maxLength, ErrorCode errorCode, String message) {
        if (string != null && string.length() > maxLength) {
            throw new BusinessException(errorCode, message);
        }
    }
    
    public static void hasLengthBetween(String string, int minLength, int maxLength, ErrorCode errorCode, String message) {
        if (string == null || string.length() < minLength || string.length() > maxLength) {
            throw new BusinessException(errorCode, message);
        }
    }
    
    public static void equals(Object object1, Object object2, ErrorCode errorCode, String message) {
        if (!Objects.equals(object1, object2)) {
            throw new BusinessException(errorCode, message);
        }
    }
    
    public static void notEquals(Object object1, Object object2, ErrorCode errorCode, String message) {
        if (Objects.equals(object1, object2)) {
            throw new BusinessException(errorCode, message);
        }
    }
    
    public static void isPositive(Number number, ErrorCode errorCode, String message) {
        if (number == null || number.doubleValue() <= 0) {
            throw new BusinessException(errorCode, message);
        }
    }
    
    public static void isNegative(Number number, ErrorCode errorCode, String message) {
        if (number == null || number.doubleValue() >= 0) {
            throw new BusinessException(errorCode, message);
        }
    }
    
    public static void isZero(Number number, ErrorCode errorCode, String message) {
        if (number == null || number.doubleValue() != 0) {
            throw new BusinessException(errorCode, message);
        }
    }
    
    public static void isNotZero(Number number, ErrorCode errorCode, String message) {
        if (number == null || number.doubleValue() == 0) {
            throw new BusinessException(errorCode, message);
        }
    }
    
    public static void isInRange(Number number, Number min, Number max, ErrorCode errorCode, String message) {
        if (number == null || number.doubleValue() < min.doubleValue() || number.doubleValue() > max.doubleValue()) {
            throw new BusinessException(errorCode, message);
        }
    }
    
    public static void matchesPattern(String string, String pattern, ErrorCode errorCode, String message) {
        notEmpty(string, errorCode, message);
        if (!string.matches(pattern)) {
            throw new BusinessException(errorCode, message);
        }
    }
    
    public static void isEmail(String email, ErrorCode errorCode, String message) {
        notEmpty(email, errorCode, message);
        String emailPattern = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        matchesPattern(email, emailPattern, errorCode, message);
    }
    
    public static void isPhoneNumber(String phone, ErrorCode errorCode, String message) {
        notEmpty(phone, errorCode, message);
        String phonePattern = "^[+]?[0-9]{10,15}$";
        matchesPattern(phone, phonePattern, errorCode, message);
    }
    
    public static void isUrl(String url, ErrorCode errorCode, String message) {
        notEmpty(url, errorCode, message);
        String urlPattern = "^(https?|ftp)://[^\\s/$.?#].[^\\s]*$";
        matchesPattern(url, urlPattern, errorCode, message);
    }
    
    public static void isFuture(java.time.LocalDateTime dateTime, ErrorCode errorCode, String message) {
        notNull(dateTime, errorCode, message);
        if (!dateTime.isAfter(java.time.LocalDateTime.now())) {
            throw new BusinessException(errorCode, message);
        }
    }
    
    public static void isPast(java.time.LocalDateTime dateTime, ErrorCode errorCode, String message) {
        notNull(dateTime, errorCode, message);
        if (!dateTime.isBefore(java.time.LocalDateTime.now())) {
            throw new BusinessException(errorCode, message);
        }
    }
    
    public static void isFuture(java.time.LocalDate date, ErrorCode errorCode, String message) {
        notNull(date, errorCode, message);
        if (!date.isAfter(java.time.LocalDate.now())) {
            throw new BusinessException(errorCode, message);
        }
    }
    
    public static void isPast(java.time.LocalDate date, ErrorCode errorCode, String message) {
        notNull(date, errorCode, message);
        if (!date.isBefore(java.time.LocalDate.now())) {
            throw new BusinessException(errorCode, message);
        }
    }
    
    public static void validateAndThrow(boolean condition, Supplier<BusinessException> exceptionSupplier) {
        if (!condition) {
            throw exceptionSupplier.get();
        }
    }
    
    public static void validateOrThrow(boolean condition, ErrorCode errorCode, String message) {
        if (!condition) {
            throw new BusinessException(errorCode, message);
        }
    }
    
    public static void checkState(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }
    
    public static void checkArgument(boolean condition, String message) {
        if (!condition) {
            throw new IllegalArgumentException(message);
        }
    }
    
    public static void checkNotNull(Object object, String message) {
        if (object == null) {
            throw new NullPointerException(message);
        }
    }
}
