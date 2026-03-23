package com.zeroauth.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zeroauth.model.UserBehaviorEmbedding;
import com.zeroauth.repository.UserBehaviorEmbeddingRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BehaviorProfileService {
    private static final Logger log = LoggerFactory.getLogger(BehaviorProfileService.class);
    private final UserBehaviorEmbeddingRepository repository;
    private final RedisTemplate<String, String> redisTemplate;
    private final ObjectMapper objectMapper;

    public void saveEmbedding(String userId, float[] embedding, String sessionId) {
        UserBehaviorEmbedding entity = new UserBehaviorEmbedding();
        entity.setUserId(userId);
        entity.setEmbedding(embedding);
        entity.setSessionId(sessionId);
        repository.save(entity);
    }

    public float[] computeCentroid(String userId) {
        LocalDateTime since = LocalDateTime.now().minusDays(30);
        List<UserBehaviorEmbedding> list = repository.findByUserIdAndCreatedAtAfter(userId, since);
        if (list.size() < 5) return null;
        
        int len = list.get(0).getEmbedding().length;
        float[] centroid = new float[len];
        for (UserBehaviorEmbedding e : list) {
            for (int i = 0; i < len; i++) centroid[i] += e.getEmbedding()[i];
        }
        for (int i = 0; i < len; i++) centroid[i] /= list.size();
        return centroid;
    }

    public double getDriftScore(String userId, float[] current) {
        try {
            String cached = redisTemplate.opsForValue().get("centroid:" + userId);
            float[] centroid;
            if (cached != null) {
                centroid = objectMapper.readValue(cached, float[].class);
            } else {
                centroid = computeCentroid(userId);
                if (centroid != null) {
                    redisTemplate.opsForValue().set("centroid:" + userId, 
                        objectMapper.writeValueAsString(centroid), Duration.ofHours(25));
                }
            }
            if (centroid == null) return 0.0;
            return 1.0 - cosineSimilarity(current, centroid);
        } catch (Exception e) {
            return 0.0;
        }
    }

    private double cosineSimilarity(float[] a, float[] b) {
        double dot = 0, magA = 0, magB = 0;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            magA += a[i] * a[i];
            magB += b[i] * b[i];
        }
        if (magA == 0 || magB == 0) return 0.0;
        return dot / (Math.sqrt(magA) * Math.sqrt(magB));
    }

    @Scheduled(cron = "0 0 2 * * *")
    public void recomputeAllCentroids() {
        log.info("Centroid recompute job started");
        List<String> userIds = repository.findDistinctUserIds();
        for (String userId : userIds) {
            float[] centroid = computeCentroid(userId);
            if (centroid != null) {
                try {
                    redisTemplate.opsForValue().set("centroid:" + userId, 
                        objectMapper.writeValueAsString(centroid), Duration.ofHours(25));
                } catch (Exception e) {
                    log.error("Failed to cache centroid for user {}", userId);
                }
            }
        }
    }
}
