package com.zeroauth.service;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DevicePostureService {
    private final RedisTemplate<String, String> redisTemplate;

    public double checkPosture(String userId, HttpServletRequest request) {
        String fp = request.getHeader("X-Device-Fingerprint");
        String ua = request.getHeader("User-Agent");
        String storedFp = redisTemplate.opsForValue().get("device:fp:" + userId);
        
        if (storedFp == null) {
            registerDevice(userId, fp, ua);
            return 0.0;
        }
        
        if (fp != null && !fp.equals(storedFp)) return 35.0;
        
        String storedUa = redisTemplate.opsForValue().get("device:ua:" + userId);
        if (storedUa != null && ua != null && !ua.equals(storedUa)) return 20.0;
        
        return 0.0;
    }

    public void registerDevice(String userId, String fp, String ua) {
        if (fp != null) redisTemplate.opsForValue().set("device:fp:" + userId, fp);
        if (ua != null) redisTemplate.opsForValue().set("device:ua:" + userId, ua);
    }
}
