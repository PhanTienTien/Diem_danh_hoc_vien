package com.tientien.common.exception;

import lombok.Getter;

@Getter
public enum ErrorCode {
    // Common errors
    INVALID_REQUEST(400, "Invalid request"),
    UNAUTHORIZED(401, "Unauthorized"),
    FORBIDDEN(403, "Forbidden"),
    NOT_FOUND(404, "Resource not found"),
    INTERNAL_SERVER_ERROR(500, "Internal server error"),
    
    // Auth errors
    USER_NOT_FOUND(1001, "User not found"),
    INVALID_CREDENTIALS(1002, "Invalid username or password"),
    USER_LOCKED(1003, "User account is locked"),
    USER_DISABLED(1004, "User account is disabled"),
    INVALID_TOKEN(1005, "Invalid token"),
    TOKEN_EXPIRED(1006, "Token has expired"),
    TOKEN_BLACKLISTED(1007, "Token has been blacklisted"),
    EMAIL_NOT_VERIFIED(1008, "Email not verified. Please verify your email first."),
    
    // OTP errors
    OTP_INVALID(2001, "Invalid OTP"),
    OTP_EXPIRED(2002, "OTP has expired"),
    OTP_RATE_LIMIT_EXCEEDED(2003, "OTP request rate limit exceeded"),
    OTP_SEND_FAILED(2004, "Failed to send OTP"),
    
    // Rate limit errors
    RATE_LIMIT_EXCEEDED(3001, "Rate limit exceeded"),
    LOGIN_ATTEMPTS_EXCEEDED(3002, "Too many failed login attempts"),
    
    // Validation errors
    EMAIL_ALREADY_EXISTS(4001, "Email already exists"),
    USERNAME_ALREADY_EXISTS(4002, "Username already exists"),
    INVALID_EMAIL_FORMAT(4003, "Invalid email format"),
    PASSWORD_TOO_WEAK(4004, "Password is too weak"),
    
    // TNTT errors
    STUDENT_NOT_FOUND(5001, "Student not found"),
    STUDENT_ALREADY_ENROLLED(5002, "Student is already enrolled in a class"),
    STUDENT_ALREADY_EXISTS(5003, "Student already exists"),
    STUDENT_CODE_EXISTS(5004, "Student code already exists"),
    STUDENT_EMAIL_EXISTS(5005, "Student email already exists"),
    STUDENT_PHONE_EXISTS(5006, "Student phone already exists"),
    STUDENT_INACTIVE(5007, "Student is inactive"),
    STUDENT_GRADUATED(5008, "Student has graduated"),
    INVALID_STUDENT_STATUS(5009, "Invalid student status"),
    STUDENT_NOT_IN_CLASS(5010, "Student is not enrolled in this class"),
    
    CLASS_NOT_FOUND(5101, "Class not found"),
    CLASS_ALREADY_EXISTS(5102, "Class already exists"),
    CLASS_NAME_EXISTS(5103, "Class name already exists"),
    CLASS_FULL(5104, "Class is full"),
    CLASS_INACTIVE(5105, "Class is inactive"),
    INVALID_GRADE_LEVEL(5106, "Invalid grade level"),
    ENROLLMENT_FAILED(5107, "Enrollment failed"),
    ALREADY_ENROLLED(5108, "Student already enrolled"),
    ENROLLMENT_FULL(5109, "Enrollment is full"),
    
    QR_CODE_INVALID(5201, "Invalid QR code"),
    QR_CODE_EXPIRED(5202, "QR code has expired"),
    QR_CODE_USED(5203, "QR code has been used"),
    ATTENDANCE_NOT_FOUND(5204, "Attendance record not found"),
    ATTENDANCE_ALREADY_RECORDED(5205, "Attendance already recorded for today"),
    INVALID_ATTENDANCE_STATUS(5206, "Invalid attendance status"),
    ATTENDANCE_DATE_INVALID(5207, "Invalid attendance date"),
    ATTENDANCE_FUTURE_DATE(5208, "Cannot record attendance for future date"),
    INVALID_DATE_RANGE(5209, "Invalid date range"),

    // Attendance Warning errors
    WARNING_NOT_FOUND(5401, "Attendance warning not found"),
    WARNING_ALREADY_EXISTS(5402, "Attendance warning already exists for today"),
    WARNING_CREATE_FAILED(5403, "Failed to create attendance warning"),
    WARNING_ACKNOWLEDGE_FAILED(5404, "Failed to acknowledge warning"),

    // GLV errors
    GLV_NOT_FOUND(5301, "GLV not found"),
    GLV_ALREADY_EXISTS(5302, "GLV already exists"),
    PHONE_NUMBER_ALREADY_EXISTS(5303, "Phone number already exists"),
    GLV_INACTIVE(5304, "GLV is inactive"),
    INVALID_GLV_POSITION(5305, "Invalid GLV position"),
    
    // Database errors
    DATABASE_ERROR(6001, "Database error"),
    DATA_INTEGRITY_VIOLATION(6002, "Data integrity violation"),
    FOREIGN_KEY_VIOLATION(6003, "Foreign key violation"),
    UNIQUE_CONSTRAINT_VIOLATION(6004, "Unique constraint violation"),
    
    // Network errors
    NETWORK_ERROR(7001, "Network error"),
    CONNECTION_TIMEOUT(7002, "Connection timeout"),
    SERVICE_UNREACHABLE(7003, "Service unreachable"),
    
    // Email errors
    EMAIL_SEND_FAILED(8001, "Failed to send email"),
    EMAIL_INVALID(8002, "Invalid email address"),
    EMAIL_NOT_CONFIGURED(8003, "Email service not configured"),
    
    // Redis errors
    REDIS_CONNECTION_FAILED(9001, "Redis connection failed"),
    REDIS_TIMEOUT(9002, "Redis operation timeout"),
    REDIS_KEY_NOT_FOUND(9003, "Redis key not found"),
    
    // File errors
    FILE_NOT_FOUND(10001, "File not found"),
    FILE_TOO_LARGE(10002, "File is too large"),
    INVALID_FILE_FORMAT(10003, "Invalid file format"),
    FILE_UPLOAD_FAILED(10004, "File upload failed"),
    
    // Business logic errors
    BUSINESS_RULE_VIOLATION(11001, "Business rule violation"),
    OPERATION_NOT_ALLOWED(11002, "Operation not allowed"),
    INSUFFICIENT_PERMISSIONS(11003, "Insufficient permissions"),
    RESOURCE_LOCKED(11004, "Resource is locked"),
    DEPENDENCY_NOT_FOUND(11005, "Required dependency not found"),
    
    // Configuration errors
    CONFIGURATION_ERROR(12001, "Configuration error"),
    MISSING_CONFIGURATION(12002, "Missing required configuration"),
    INVALID_CONFIGURATION(12003, "Invalid configuration"),
    
    // Validation errors
    REQUIRED_FIELD_MISSING(13001, "Required field is missing"),
    INVALID_FORMAT(13002, "Invalid data format"),
    INVALID_LENGTH(13003, "Invalid data length"),
    INVALID_RANGE(13004, "Value out of valid range"),
    INVALID_ENUM_VALUE(13005, "Invalid enum value");
    
    private final int code;
    private final String message;
    
    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
