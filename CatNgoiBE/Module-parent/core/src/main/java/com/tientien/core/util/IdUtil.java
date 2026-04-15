package com.tientien.core.util;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicLong;

public class IdUtil {
    
    private static final AtomicLong sequence = new AtomicLong(0);
    
    public static String generateUUID() {
        return UUID.randomUUID().toString();
    }
    
    public static String generateShortUUID() {
        UUID uuid = UUID.randomUUID();
        String uuidStr = uuid.toString().replace("-", "");
        return uuidStr.substring(0, 8);
    }
    
    public static String generateNumericId(int length) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(ThreadLocalRandom.current().nextInt(0, 10));
        }
        return sb.toString();
    }
    
    public static String generateAlphanumericId(int length) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(ThreadLocalRandom.current().nextInt(chars.length())));
        }
        return sb.toString();
    }
    
    public static long generateTimestampId() {
        return System.currentTimeMillis();
    }
    
    public static String generateTimestampBasedId(String prefix) {
        long timestamp = System.currentTimeMillis();
        long seq = sequence.getAndIncrement() % 1000;
        return String.format("%s%d%03d", prefix, timestamp, seq);
    }
    
    public static String generateStudentCode() {
        String date = java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd"));
        String random = generateAlphanumericId(6);
        return "STU" + date + random;
    }
    
    public static String generateClassCode() {
        String year = java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy"));
        String random = generateAlphanumericId(4);
        return "CLS" + year + random;
    }
    
    public static String generateAttendanceCode() {
        return generateAlphanumericId(16);
    }
    
    public static String generateQrCode() {
        return generateUUID();
    }
    
    public static String generateSessionId() {
        return generateUUID();
    }
    
    public static String generateToken() {
        return generateUUID();
    }
    
    public static String generateApiKey() {
        return generateAlphanumericId(32);
    }
    
    public static String generateReferenceId() {
        return "REF" + generateTimestampBasedId("");
    }
    
    public static String generateTransactionId() {
        return "TXN" + generateTimestampBasedId("");
    }
    
    public static String generateOrderId() {
        return "ORD" + generateTimestampBasedId("");
    }
    
    public static boolean isValidUUID(String uuid) {
        if (uuid == null) {
            return false;
        }
        try {
            UUID.fromString(uuid);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
    
    public static String maskId(String id, int visibleChars) {
        if (id == null || id.length() <= visibleChars) {
            return id;
        }
        String visible = id.substring(0, visibleChars);
        String masked = "*".repeat(id.length() - visibleChars);
        return visible + masked;
    }
    
    public static String maskEmail(String email) {
        if (email == null || !email.contains("@")) {
            return email;
        }
        String[] parts = email.split("@");
        String username = parts[0];
        String domain = parts[1];
        
        if (username.length() <= 2) {
            return username + "@" + domain;
        }
        
        String visible = username.substring(0, 2);
        String masked = "*".repeat(username.length() - 2);
        return visible + masked + "@" + domain;
    }
    
    public static String maskPhone(String phone) {
        if (phone == null || phone.length() <= 4) {
            return phone;
        }
        String visible = phone.substring(0, 4);
        String masked = "*".repeat(phone.length() - 4);
        return visible + masked;
    }
}
