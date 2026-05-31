package com.tientien.core.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class RedisService {
    
    private final RedisTemplate<String, Object> redisTemplate;
    
    public void set(String key, Object value) {
        try {
            redisTemplate.opsForValue().set(key, value);
            log.debug("Set key: {}", key);
        } catch (Exception e) {
            log.error("Error setting key {}: {}", key, e.getMessage());
            throw e;
        }
    }
    
    public void set(String key, Object value, long timeout, TimeUnit timeUnit) {
        try {
            redisTemplate.opsForValue().set(key, value, timeout, timeUnit);
            log.debug("Set key: {} with TTL: {} {}", key, timeout, timeUnit);
        } catch (Exception e) {
            log.error("Error setting key {} with TTL: {} {}: {}", key, timeout, timeUnit, e.getMessage());
            throw e;
        }
    }
    
    public Object get(String key) {
        try {
            Object value = redisTemplate.opsForValue().get(key);
            log.debug("Get key: {}", key);
            return value;
        } catch (Exception e) {
            log.error("Error getting key {}: {}", key, e.getMessage());
            throw e;
        }
    }
    
    public <T> T get(String key, Class<T> clazz) {
        try {
            Object value = redisTemplate.opsForValue().get(key);
            if (value != null && clazz.isInstance(value)) {
                return clazz.cast(value);
            }
            return null;
        } catch (Exception e) {
            log.error("Error getting key {} as {}: {}", key, clazz.getSimpleName(), e.getMessage());
            throw e;
        }
    }
    
    public void delete(String key) {
        try {
            Boolean result = redisTemplate.delete(key);
            log.debug("Delete key: {} -> {}", key, result);
        } catch (Exception e) {
            log.error("Error deleting key {}: {}", key, e.getMessage());
            throw e;
        }
    }
    
    public boolean exists(String key) {
        try {
            Boolean result = redisTemplate.hasKey(key);
            log.debug("Exists key: {} -> {}", key, result);
            return Boolean.TRUE.equals(result);
        } catch (Exception e) {
            log.error("Error checking existence of key {}: {}", key, e.getMessage());
            throw e;
        }
    }
    
    public boolean expire(String key, long timeout, TimeUnit timeUnit) {
        try {
            Boolean result = redisTemplate.expire(key, timeout, timeUnit);
            log.debug("Set expire for key: {} -> {} {}", key, timeout, timeUnit);
            return Boolean.TRUE.equals(result);
        } catch (Exception e) {
            log.error("Error setting expire for key {}: {} {}: {}", key, timeout, timeUnit, e.getMessage());
            throw e;
        }
    }
    
    public long getExpire(String key) {
        try {
            Long result = redisTemplate.getExpire(key);
            log.debug("Get expire for key: {} -> {}", key, result);
            return result != null ? result : -1;
        } catch (Exception e) {
            log.error("Error getting expire for key {}: {}", key, e.getMessage());
            throw e;
        }
    }
    
    public void increment(String key) {
        try {
            redisTemplate.opsForValue().increment(key);
            log.debug("Increment key: {}", key);
        } catch (Exception e) {
            log.error("Error incrementing key {}: {}", key, e.getMessage());
            throw e;
        }
    }

    public void increment(String key, long delta) {
        try {
            redisTemplate.opsForValue().increment(key, delta);
            log.debug("Increment key: {} by {}", key, delta);
        } catch (Exception e) {
            log.error("Error incrementing key {} by {}: {}", key, delta, e.getMessage());
            throw e;
        }
    }

    /**
     * Atomically increments key and sets TTL on first use (when count == 1).
     * Returns the new count after increment.
     */
    public long incrementAndGetWithTtl(String key, long timeout, TimeUnit timeUnit) {
        try {
            Long count = redisTemplate.opsForValue().increment(key);
            if (count == null) count = 1L;
            if (count == 1) {
                redisTemplate.expire(key, timeout, timeUnit);
            }
            log.debug("IncrementAndGet key: {} -> {}", key, count);
            return count;
        } catch (Exception e) {
            log.error("Error incrementAndGet key {}: {}", key, e.getMessage());
            throw e;
        }
    }
}
