package com.zeroauth.risk;

import com.zeroauth.model.BehaviorData;
import com.zeroauth.service.BehaviorEmbeddingService;
import com.zeroauth.service.BehaviorProfileService;
import com.zeroauth.behavioral.KeystrokeDynamicsAnalyzer;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class RiskEngineService {
    private final BehaviorEmbeddingService behaviorEmbeddingService;
    private final BehaviorProfileService behaviorProfileService;
    private final KeystrokeDynamicsAnalyzer keystrokeDynamicsAnalyzer;
    private final RedisTemplate<String, String> redisTemplate;

    private double lastKeystrokeScore = 0.0;

    public double getLastKeystrokeScore() {
        return this.lastKeystrokeScore;
    }

    public double calculateRisk(String userId, BehaviorData data, float[] embedding) {
        double score = 0.0;

        // Signal 1: Embedding anomaly (30% weight)
        double anomaly = behaviorEmbeddingService.getAnomalyScore(userId, data);
        score += anomaly * 0.30;

        // Signal 2: Long-term drift
        double drift = behaviorProfileService.getDriftScore(userId, embedding);
        if (drift > 0.7) score += 40;
        else if (drift > 0.4) score += 20;
        else if (drift > 0.2) score += 10;

        // Signal 3: IP mismatch
        String lastIp = redisTemplate.opsForValue().get("last:ip:" + userId);
        if (lastIp != null && !lastIp.equals(data.getIpAddress())) score += 30;
        redisTemplate.opsForValue().set("last:ip:" + userId, data.getIpAddress(), Duration.ofHours(24));

        // Signal 4: Keystroke anomaly
        if (data.getKeystrokeEvents() != null && !data.getKeystrokeEvents().isEmpty()) {
            this.lastKeystrokeScore = keystrokeDynamicsAnalyzer.analyze(userId, data.getKeystrokeEvents());
            if (this.lastKeystrokeScore > 0.8) score += 25;
        } else {
            this.lastKeystrokeScore = 0.0;
        }

        // Signal 5: Request rate
        if (data.getRequestsPerMinute() > 60) score += 20;

        return Math.min(score, 100.0);
    }
}
