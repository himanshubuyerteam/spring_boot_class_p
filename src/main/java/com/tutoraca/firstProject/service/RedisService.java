package com.tutoraca.firstProject.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.concurrent.TimeUnit;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class RedisService {

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public RedisService(StringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    public void save(String key, String value) {
        redisTemplate.opsForValue().set(key, value);
    }

    public void save(String key, String value, long timeout,
                     TimeUnit timeUnit) {
        redisTemplate.opsForValue().set(key, value, timeout, timeUnit);
    }

    public String get(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    public Long getExpire(String key) {
        return redisTemplate.getExpire(key);
    }

    public <T> void saveObject(String key, T value, long timeout, TimeUnit timeUnit) {
        try {
            save(key, objectMapper.writeValueAsString(value), timeout, timeUnit);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Failed to write value to Redis", exception);
        }
    }

    public <T> T getObject(String key, Class<T> type) {
        String value = get(key);

        if (value == null) {
            return null;
        }

        try {
            return objectMapper.readValue(value, type);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Failed to read value from Redis", exception);
        }
    }
}
