package com.zeroauth.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class CertificateRevokedEvent extends ApplicationEvent {
    private final String fingerprint;
    private final String userId;
    private final String deviceId;
    private final String reason;

    public CertificateRevokedEvent(Object source, String fingerprint, String userId, String deviceId, String reason) {
        super(source);
        this.fingerprint = fingerprint;
        this.userId = userId;
        this.deviceId = deviceId;
        this.reason = reason;
    }
}
