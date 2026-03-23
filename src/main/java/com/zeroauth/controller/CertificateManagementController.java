package com.zeroauth.controller;

import com.zeroauth.model.DeviceCertificate;
import com.zeroauth.repository.DeviceCertificateRepository;
import com.zeroauth.service.CertificateRevocationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/certificates")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class CertificateManagementController {
    private final CertificateRevocationService revocationService;
    private final DeviceCertificateRepository repository;

    @DeleteMapping("/{fingerprint}")
    public ResponseEntity<Map<String, Object>> revoke(@PathVariable String fingerprint) {
        revocationService.revokeCertificate(fingerprint, "ADMIN_REVOKED", "ADMIN");
        return ResponseEntity.ok(Map.of("revoked", true, "fingerprint", fingerprint));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<DeviceCertificate>> listForUser(@PathVariable String userId) {
        return ResponseEntity.ok(repository.findByUserIdAndRevokedFalse(userId));
    }

    @PostMapping("/user/{userId}/revoke-all")
    public ResponseEntity<Map<String, Integer>> revokeAll(@PathVariable String userId) {
        List<DeviceCertificate> active = repository.findByUserIdAndRevokedFalse(userId);
        revocationService.revokeAllForUser(userId, "ADMIN_REVOKED_ALL", "ADMIN");
        return ResponseEntity.ok(Map.of("revokedCount", active.size()));
    }
}
