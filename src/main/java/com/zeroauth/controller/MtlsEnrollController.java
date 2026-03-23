package com.zeroauth.controller;

import com.zeroauth.dto.CertificateIssuanceResult;
import com.zeroauth.security.JwtService;
import com.zeroauth.service.CertificateIssuanceService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/auth/mtls")
@RequiredArgsConstructor
public class MtlsEnrollController {
    private final CertificateIssuanceService certIssuanceService;
    private final JwtService jwtService;

    @PostMapping("/enroll")
    public ResponseEntity<byte[]> enroll(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        String token = authHeader.substring(7);
        String userId = jwtService.extractUserId(token);
        String email = jwtService.extractEmail(token);
        String deviceId = Optional.ofNullable(request.getHeader("X-Device-ID"))
                .orElse(UUID.randomUUID().toString());

        CertificateIssuanceResult result = certIssuanceService.issueCertificate(userId, deviceId, email);

        return ResponseEntity.ok()
                .header("Content-Type", "application/x-pkcs12")
                .header("Content-Disposition", "attachment; filename=zeroauth-device.p12")
                .header("X-Cert-Password", result.p12Password())
                .header("X-Cert-Serial", result.certSerial())
                .header("X-Cert-Expires", result.expiresAt().toString())
                .body(result.p12Bytes());
    }

    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> status(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        String token = authHeader.substring(7);
        String userId = jwtService.extractUserId(token);
        String deviceId = request.getHeader("X-Device-ID");
        boolean enrolled = certIssuanceService.hasValidCertificate(userId, deviceId);
        return ResponseEntity.ok(Map.of("enrolled", enrolled, "userId", userId, "deviceId", deviceId));
    }
}
