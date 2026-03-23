package com.zeroauth.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "device_certificates")
@Data
@NoArgsConstructor
public class DeviceCertificate {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;
    
    private String userId;
    private String deviceId;
    
    @Column(name = "certificate_fingerprint", unique = true, nullable = false)
    private String certificateFingerprint;
    
    private String certificateSubject;
    private String certificateSerial;
    
    private LocalDateTime issuedAt = LocalDateTime.now();
    private LocalDateTime expiresAt;
    
    private boolean revoked = false;
    private LocalDateTime revokedAt;
    private String revocationReason;

    public boolean isValid() {
        return !revoked && expiresAt != null && expiresAt.isAfter(LocalDateTime.now());
    }
}
