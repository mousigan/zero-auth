package com.zeroauth.dto;

public record MtlsValidationResult(
    Status status,
    String userId,
    String deviceId,
    String fingerprint,
    String failReason
) {
    public enum Status { 
        VALID, NO_CERTIFICATE, CERT_EXPIRED, CERT_REVOKED,
        FINGERPRINT_NOT_FOUND, USER_MISMATCH, PARSE_ERROR 
    }

    public static MtlsValidationResult valid(String userId, String deviceId, String fp) {
        return new MtlsValidationResult(Status.VALID, userId, deviceId, fp, null);
    }

    public static MtlsValidationResult failure(Status status, String reason) {
        return new MtlsValidationResult(status, null, null, null, reason);
    }
}
