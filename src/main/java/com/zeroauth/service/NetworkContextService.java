package com.zeroauth.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NetworkContextService {
    private final RedisTemplate<String, String> redisTemplate;

    public double getNetworkRisk(String userId, String ip) {
        if (ip == null) return 10.0;
        if (Boolean.TRUE.equals(redisTemplate.opsForSet().isMember("trusted:ips:" + userId, ip))) return 0.0;
        if (isPrivateIp(ip)) return 5.0;
        return 30.0;
    }

    public void addTrustedIp(String userId, String ip) {
        redisTemplate.opsForSet().add("trusted:ips:" + userId, ip);
    }

    private boolean isPrivateIp(String ip) {
        return ip.startsWith("10.") || ip.startsWith("192.168.")
                || ip.startsWith("127.") || ip.equals("0:0:0:0:0:0:0:1")
                || (ip.startsWith("172.") && isIn172Range(ip));
    }

    private boolean isIn172Range(String ip) {
        String[] parts = ip.split("\\.");
        if (parts.length < 2) return false;
        try {
            int second = Integer.parseInt(parts[1]);
            return second >= 16 && second <= 31;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
