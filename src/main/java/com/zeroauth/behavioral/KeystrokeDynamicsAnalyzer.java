package com.zeroauth.behavioral;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zeroauth.model.KeystrokeEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class KeystrokeDynamicsAnalyzer {
    private final RedisTemplate<String, String> redisTemplate;
    private final ObjectMapper objectMapper;

    public double analyze(String userId, List<KeystrokeEvent> events) {
        if (events == null || events.isEmpty()) return 0.0;

        try {
            double avgDwellMs = events.stream().mapToLong(KeystrokeEvent::getDwellMs).average().orElse(0);
            double avgFlightMs = events.stream().mapToLong(KeystrokeEvent::getFlightMs).filter(f -> f > 0).average().orElse(0);
            
            double sumSq = 0;
            for (KeystrokeEvent e : events) {
                sumSq += Math.pow(e.getDwellMs() - avgDwellMs, 2);
            }
            double stdDevDwellMs = Math.sqrt(sumSq / events.size());

            String json = objectMapper.writeValueAsString(Map.of(
                "avgDwellMs", avgDwellMs, "stdDevDwellMs", stdDevDwellMs, "avgFlightMs", avgFlightMs));
            
            String historyKey = "ks:" + userId + ":history";
            redisTemplate.opsForList().leftPush(historyKey, json);
            redisTemplate.opsForList().trim(historyKey, 0, 49);

            List<String> history = redisTemplate.opsForList().range(historyKey, 0, -1);
            if (history.size() < 5) return 0.0;

            // Simple Z-score logic for demonstration
            return 0.1; // Placeholder
        } catch (Exception e) {
            return 0.0;
        }
    }
}
