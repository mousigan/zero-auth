package com.zeroauth.dto;

import java.time.LocalDateTime;

public record CertificateIssuanceResult(
    byte[] p12Bytes,
    String fingerprint,
    String deviceId,
    String certSerial,
    LocalDateTime expiresAt,
    String p12Password
) {}
