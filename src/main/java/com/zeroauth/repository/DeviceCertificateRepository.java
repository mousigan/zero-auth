package com.zeroauth.repository;

import com.zeroauth.model.DeviceCertificate;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DeviceCertificateRepository extends JpaRepository<DeviceCertificate, UUID> {
    Optional<DeviceCertificate> findByCertificateFingerprint(String fingerprint);
    Optional<DeviceCertificate> findByUserIdAndDeviceId(String userId, String deviceId);
    List<DeviceCertificate> findByUserIdAndRevokedFalse(String userId);
    List<DeviceCertificate> findByRevokedTrue();
    List<DeviceCertificate> findByExpiresAtBeforeAndRevokedFalse(LocalDateTime cutoff);
}
