package com.zeroauth.ztna;

import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class ResourcePolicy {
    private final AntPathMatcher matcher = new AntPathMatcher();
    private final Map<String, Integer> thresholds = new LinkedHashMap<>();

    public ResourcePolicy() {
        thresholds.put("/api/admin/**", 15);
        thresholds.put("/api/export/**", 20);
        thresholds.put("/api/transactions/**", 30);
        thresholds.put("/api/settings/**", 40);
        thresholds.put("/api/**", 55);  // default catch-all
    }

    public int getThreshold(String path) {
        for (Map.Entry<String, Integer> e : thresholds.entrySet()) {
            if (matcher.match(e.getKey(), path)) return e.getValue();
        }
        return 55;
    }
}
