package com.tientien.common.validator;

import lombok.extern.slf4j.Slf4j;

import java.util.Collection;
import java.util.Objects;
import java.util.regex.Pattern;

@Slf4j
public class ValidationUtil {
    
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );
    
    private static final Pattern PHONE_PATTERN = Pattern.compile(
        "^[+]?[0-9]{10,15}$"
    );
    
    private static final Pattern URL_PATTERN = Pattern.compile(
        "^(https?|ftp)://[^\\s/$.?#].[^\\s]*$"
    );
    
    private static final Pattern STRONG_PASSWORD_PATTERN = Pattern.compile(
        "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!])(?=\\S+$).{8,}$"
    );
    
    private static final Pattern USERNAME_PATTERN = Pattern.compile(
        "^[a-zA-Z0-9_]{3,20}$"
    );
    
    private static final Pattern STUDENT_CODE_PATTERN = Pattern.compile(
        "^STU[0-9]{8}[A-Z0-9]{6}$"
    );
    
    private static final Pattern CLASS_CODE_PATTERN = Pattern.compile(
        "^CLS[0-9]{4}[A-Z0-9]{4}$"
    );
    
    // Basic validation methods
    public static boolean isNull(Object object) {
        return object == null;
    }
    
    public static boolean isNotNull(Object object) {
        return object != null;
    }
    
    public static boolean isEmpty(String string) {
        return string == null || string.trim().isEmpty();
    }
    
    public static boolean isNotEmpty(String string) {
        return !isEmpty(string);
    }
    
    public static boolean isEmpty(Collection<?> collection) {
        return collection == null || collection.isEmpty();
    }
    
    public static boolean isNotEmpty(Collection<?> collection) {
        return !isEmpty(collection);
    }
    
    public static boolean equals(Object obj1, Object obj2) {
        return Objects.equals(obj1, obj2);
    }
    
    public static boolean notEquals(Object obj1, Object obj2) {
        return !Objects.equals(obj1, obj2);
    }
    
    // String validation methods
    public static boolean hasLength(String string, int minLength) {
        return isNotEmpty(string) && string.length() >= minLength;
    }
    
    public static boolean hasMaxLength(String string, int maxLength) {
        return string == null || string.length() <= maxLength;
    }
    
    public static boolean hasLengthBetween(String string, int minLength, int maxLength) {
        return string != null && string.length() >= minLength && string.length() <= maxLength;
    }
    
    public static boolean matchesPattern(String string, String pattern) {
        if (isEmpty(string)) {
            return false;
        }
        return Pattern.compile(pattern).matcher(string).matches();
    }
    
    public static boolean isNumeric(String string) {
        if (isEmpty(string)) {
            return false;
        }
        return string.matches("-?\\d+(\\.\\d+)?");
    }
    
    public static boolean isAlpha(String string) {
        if (isEmpty(string)) {
            return false;
        }
        return string.matches("[a-zA-Z]+");
    }
    
    public static boolean isAlphanumeric(String string) {
        if (isEmpty(string)) {
            return false;
        }
        return string.matches("[a-zA-Z0-9]+");
    }
    
    // Business validation methods
    public static boolean isValidEmail(String email) {
        return isNotEmpty(email) && EMAIL_PATTERN.matcher(email).matches();
    }
    
    public static boolean isValidPhone(String phone) {
        return isNotEmpty(phone) && PHONE_PATTERN.matcher(phone).matches();
    }
    
    public static boolean isValidUrl(String url) {
        return isNotEmpty(url) && URL_PATTERN.matcher(url).matches();
    }
    
    public static boolean isValidUsername(String username) {
        return isNotEmpty(username) && USERNAME_PATTERN.matcher(username).matches();
    }
    
    public static boolean isValidPassword(String password) {
        return isNotEmpty(password) && STRONG_PASSWORD_PATTERN.matcher(password).matches();
    }
    
    public static boolean isValidStudentCode(String studentCode) {
        return isNotEmpty(studentCode) && STUDENT_CODE_PATTERN.matcher(studentCode).matches();
    }
    
    public static boolean isValidClassCode(String classCode) {
        return isNotEmpty(classCode) && CLASS_CODE_PATTERN.matcher(classCode).matches();
    }
    
    // Number validation methods
    public static boolean isPositive(Number number) {
        return number != null && number.doubleValue() > 0;
    }
    
    public static boolean isNegative(Number number) {
        return number != null && number.doubleValue() < 0;
    }
    
    public static boolean isZero(Number number) {
        return number != null && number.doubleValue() == 0;
    }
    
    public static boolean isNotZero(Number number) {
        return number != null && number.doubleValue() != 0;
    }
    
    public static boolean isInRange(Number number, Number min, Number max) {
        if (number == null || min == null || max == null) {
            return false;
        }
        double value = number.doubleValue();
        return value >= min.doubleValue() && value <= max.doubleValue();
    }
    
    // Date/Time validation methods
    public static boolean isFuture(java.time.LocalDateTime dateTime) {
        return dateTime != null && dateTime.isAfter(java.time.LocalDateTime.now());
    }
    
    public static boolean isPast(java.time.LocalDateTime dateTime) {
        return dateTime != null && dateTime.isBefore(java.time.LocalDateTime.now());
    }
    
    public static boolean isFuture(java.time.LocalDate date) {
        return date != null && date.isAfter(java.time.LocalDate.now());
    }
    
    public static boolean isPast(java.time.LocalDate date) {
        return date != null && date.isBefore(java.time.LocalDate.now());
    }
    
    public static boolean isToday(java.time.LocalDate date) {
        return date != null && date.equals(java.time.LocalDate.now());
    }
    
    public static boolean isBetween(java.time.LocalDate date, java.time.LocalDate start, java.time.LocalDate end) {
        return date != null && start != null && end != null && 
               !date.isBefore(start) && !date.isAfter(end);
    }
    
    public static boolean isBetween(java.time.LocalDateTime dateTime, java.time.LocalDateTime start, java.time.LocalDateTime end) {
        return dateTime != null && start != null && end != null && 
               !dateTime.isBefore(start) && !dateTime.isAfter(end);
    }
    
    // Collection validation methods
    public static boolean hasSize(Collection<?> collection, int expectedSize) {
        return collection != null && collection.size() == expectedSize;
    }
    
    public static boolean hasMinSize(Collection<?> collection, int minSize) {
        return collection != null && collection.size() >= minSize;
    }
    
    public static boolean hasMaxSize(Collection<?> collection, int maxSize) {
        return collection != null && collection.size() <= maxSize;
    }
    
    public static boolean hasSizeBetween(Collection<?> collection, int minSize, int maxSize) {
        return collection != null && collection.size() >= minSize && collection.size() <= maxSize;
    }
    
    public static boolean containsNull(Collection<?> collection) {
        if (collection == null) {
            return true;
        }
        return collection.stream().anyMatch(Objects::isNull);
    }
    
    public static boolean containsOnlyNull(Collection<?> collection) {
        if (collection == null || collection.isEmpty()) {
            return true;
        }
        return collection.stream().allMatch(Objects::isNull);
    }
    
    public static boolean containsEmptyString(Collection<String> collection) {
        if (collection == null) {
            return true;
        }
        return collection.stream().anyMatch(ValidationUtil::isEmpty);
    }
    
    // Array validation methods
    public static boolean isEmpty(Object[] array) {
        return array == null || array.length == 0;
    }
    
    public static boolean isNotEmpty(Object[] array) {
        return !isEmpty(array);
    }
    
    public static boolean hasLength(Object[] array, int expectedLength) {
        return array != null && array.length == expectedLength;
    }
    
    public static boolean hasMinLength(Object[] array, int minLength) {
        return array != null && array.length >= minLength;
    }
    
    public static boolean hasMaxLength(Object[] array, int maxLength) {
        return array != null && array.length <= maxLength;
    }
    
    // Utility methods
    public static String getValidationMessage(String fieldName, String rule) {
        return String.format("%s %s", fieldName, rule);
    }
    
    public static String getRequiredMessage(String fieldName) {
        return getValidationMessage(fieldName, "is required");
    }
    
    public static String getInvalidFormatMessage(String fieldName) {
        return getValidationMessage(fieldName, "has invalid format");
    }
    
    public static String getMinLengthMessage(String fieldName, int minLength) {
        return getValidationMessage(fieldName, "must be at least " + minLength + " characters");
    }
    
    public static String getMaxLengthMessage(String fieldName, int maxLength) {
        return getValidationMessage(fieldName, "must not exceed " + maxLength + " characters");
    }
    
    public static String getRangeMessage(String fieldName, Number min, Number max) {
        return getValidationMessage(fieldName, "must be between " + min + " and " + max);
    }
    
    // Logging validation results
    public static void logValidationResult(String fieldName, boolean isValid, String message) {
        if (isValid) {
            log.debug("Validation passed for field: {}", fieldName);
        } else {
            log.warn("Validation failed for field: {} - {}", fieldName, message);
        }
    }
    
    // Chain validation builder
    public static ValidationChain validate(String fieldName) {
        return new ValidationChain(fieldName);
    }
    
    public static class ValidationChain {
        private final String fieldName;
        private Object value;
        private boolean valid = true;
        private StringBuilder errorMessage = new StringBuilder();
        
        public ValidationChain(String fieldName) {
            this.fieldName = fieldName;
        }
        
        public ValidationChain value(Object value) {
            this.value = value;
            return this;
        }
        
        public ValidationChain notNull(String message) {
            if (valid && value == null) {
                valid = false;
                errorMessage.append(message);
            }
            return this;
        }
        
        public ValidationChain notEmpty(String message) {
            if (valid && (value instanceof String && ((String) value).trim().isEmpty())) {
                valid = false;
                errorMessage.append(message);
            }
            return this;
        }
        
        public ValidationChain minLength(int min, String message) {
            if (valid && value instanceof String && ((String) value).length() < min) {
                valid = false;
                errorMessage.append(message);
            }
            return this;
        }
        
        public ValidationChain maxLength(int max, String message) {
            if (valid && value instanceof String && ((String) value).length() > max) {
                valid = false;
                errorMessage.append(message);
            }
            return this;
        }
        
        public ValidationChain email(String message) {
            if (valid && value instanceof String && !isValidEmail((String) value)) {
                valid = false;
                errorMessage.append(message);
            }
            return this;
        }
        
        public boolean isValid() {
            return valid;
        }
        
        public String getErrorMessage() {
            return errorMessage.toString();
        }
        
        public void throwIfInvalid(String errorCode) {
            if (!valid) {
                throw new com.tientien.common.exception.BusinessException(
                    com.tientien.common.exception.ErrorCode.valueOf(errorCode), 
                    getErrorMessage()
                );
            }
        }
    }
}
