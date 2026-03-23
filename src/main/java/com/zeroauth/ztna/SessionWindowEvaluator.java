package com.zeroauth.ztna;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SessionWindowEvaluator {
    private final RedisTemplate<String, String> redisTemplate;

    public boolean shouldReEvaluate(String userId) {
        Long count = redisTemplate.opsForValue().increment("session:req:" + userId);
        if (count != null && count == 1L) {
            redisTemplate.expire("session:req:" + userId, Duration.ofMinutes(30));
        }
        return count != null && count % 10 == 0;
    }

    public void clearSession(String userId) {
        redisTemplate.delete(List.of("session:req:" + userId, "risk:cache:" + userId));
    }
}
