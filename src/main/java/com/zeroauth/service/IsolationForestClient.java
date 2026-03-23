package com.zeroauth.service;

import com.zeroauth.model.BehaviorData;
import com.zeroauth.model.KeystrokeEvent;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import java.time.Duration;
import java.util.Map;

@Service
public class IsolationForestClient {
    private static final Logger log = LoggerFactory.getLogger(IsolationForestClient.class);
    
    @Value("${anomaly.service.url:http://anomaly-service:8081}")
    private String serviceUrl;
    
    private WebClient webClient;

    @PostConstruct
    public void init() {
        this.webClient = WebClient.builder().baseUrl(serviceUrl).build();
    }

    public double getScoreSync(String userId, BehaviorData data) {
        try {
            Map<String, Object> body = Map.of(
                "userId", userId,
                "features", Map.of(
                    "avgDwellMs", data.getKeystrokeEvents().isEmpty() ? 120.0 :
                        data.getKeystrokeEvents().stream().mapToLong(KeystrokeEvent::getDwellMs).average().orElse(120),
                    "stdDevDwellMs", 15.0,
                    "avgFlightMs", data.getKeystrokeEvents().isEmpty() ? 80.0 :
                        data.getKeystrokeEvents().stream().mapToLong(KeystrokeEvent::getFlightMs).average().orElse(80),
                    "mouseSpeed", data.getMouseSpeed(),
                    "sessionDurationMs", (double) data.getSessionDurationMs(),
                    "requestsPerMinute", (double) data.getRequestsPerMinute()
                )
            );
            Map response = webClient.post().uri("/score")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(Map.class)
                .timeout(Duration.ofMillis(500))
                .block();
            
            if (response != null && response.containsKey("isolationScore")) {
                Object score = response.get("isolationScore");
                return ((Number) score).doubleValue();
            }
            return -1.0;
        } catch (Exception e) {
            log.warn("Isolation Forest service unavailable: {}", e.getMessage());
            return -1.0;
        }
    }
}
