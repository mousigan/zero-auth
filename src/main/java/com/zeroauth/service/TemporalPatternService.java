package com.zeroauth.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TemporalPatternService {
    private final RedisTemplate<String, String> redisTemplate;

    public double getTemporalRisk(String userId) {
        int hour = LocalTime.now().getHour();
        String key = "temporal:" + userId;
        redisTemplate.opsForZSet().add(key, String.valueOf(hour), System.currentTimeMillis());
        
        Long count = redisTemplate.opsForZSet().zCard(key);
        if (count == null || count < 5) return 0.0;
        
        Set<String> members = redisTemplate.opsForZSet().range(key, 0, -1);
        if (members == null) return 0.0;
        
        List<Integer> hours = members.stream()
                .map(Integer::parseInt)
                .sorted()
                .collect(Collectors.toList());
        
        int median = hours.get(hours.size() / 2);
        int diff = Math.abs(hour - median);
        
        if (diff > 4) return 20.0;
        if (diff > 2) return 10.0;
        return 0.0;
    }
}
