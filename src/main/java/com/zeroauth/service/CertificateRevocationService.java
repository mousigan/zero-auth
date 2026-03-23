package com.zeroauth.service;

import com.zeroauth.event.CertificateRevokedEvent;
import com.zeroauth.model.DeviceCertificate;
import com.zeroauth.repository.DeviceCertificateRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CertificateRevocationService {
    private final DeviceCertificateRepository repository;
    private final RedisTemplate<String, String> redisTemplate;
    private final ApplicationEventPublisher publisher;

    @PostConstruct
    public void warmUpRevocationList() {
        List<DeviceCertificate> revoked = repository.findByRevokedTrue();
        if (!revoked.isEmpty()) {
            String[] fps = revoked.stream().map(DeviceCertificate::getCertificateFingerprint).toArray(String[]::new);
            redisTemplate.opsForSet().add("cert:revoked", fps);
        }
        log.info("CRL warm-up: {} revoked certs loaded into Redis", revoked.size());
    }

    public boolean isRevoked(String fingerprint) {
        return Boolean.TRUE.equals(redisTemplate.opsForSet().isMember("cert:revoked", fingerprint));
    }

    public void revokeCertificate(String fingerprint, String reason, String revokedBy) {
        redisTemplate.opsForSet().add("cert:revoked", fingerprint);
        DeviceCertificate dc = repository.findByCertificateFingerprint(fingerprint).orElseThrow();
        dc.setRevoked(true);
        dc.setRevokedAt(LocalDateTime.now());
        dc.setRevocationReason(reason);
        repository.save(dc);
        
        redisTemplate.delete("cert:valid:" + fingerprint);
        publisher.publishEvent(new CertificateRevokedEvent(this, fingerprint, dc.getUserId(), dc.getDeviceId(), reason));
        log.info("Certificate {} revoked by {} reason: {}", fingerprint, revokedBy, reason);
    }

    public void revokeAllForUser(String userId, String reason, String revokedBy) {
        List<DeviceCertificate> active = repository.findByUserIdAndRevokedFalse(userId);
        active.forEach(dc -> revokeCertificate(dc.getCertificateFingerprint(), reason, revokedBy));
        log.info("Revoked {} certs for user {}", active.size(), userId);
    }

    @Scheduled(cron = "0 0 3 * * *")
    public void autoRevokeExpired() {
        List<DeviceCertificate> expired = repository.findByExpiresAtBeforeAndRevokedFalse(LocalDateTime.now());
        expired.forEach(dc -> revokeCertificate(dc.getCertificateFingerprint(), "AUTO_EXPIRED", "SYSTEM"));
        log.info("Auto-revoked {} expired certs", expired.size());
    }
}
