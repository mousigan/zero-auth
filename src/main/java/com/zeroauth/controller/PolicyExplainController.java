package com.zeroauth.controller;

import com.zeroauth.model.PolicyAuditLog;
import com.zeroauth.repository.PolicyAuditLogRepository;
import com.zeroauth.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/audit")
@RequiredArgsConstructor
public class PolicyExplainController {
    private final PolicyAuditLogRepository repository;

    @GetMapping("/my-decisions")
    public ResponseEntity<List<PolicyAuditLog>> getMyDecisions() {
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        return ResponseEntity.ok(repository.findTop10ByUserIdOrderByEvaluatedAtDesc(userId));
    }

    @GetMapping("/risk-breakdown/{auditId}")
    public ResponseEntity<PolicyAuditLog> getRiskBreakdown(@PathVariable UUID auditId) {
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        return repository.findByIdAndUserId(auditId, userId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(403).build());
    }
}
