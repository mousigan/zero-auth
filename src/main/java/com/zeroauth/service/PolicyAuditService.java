package com.zeroauth.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zeroauth.event.PolicyDecisionEvent;
import com.zeroauth.model.PolicyAuditLog;
import com.zeroauth.repository.PolicyAuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PolicyAuditService {
    private final PolicyAuditLogRepository repository;

    @Async
    @EventListener(PolicyDecisionEvent.class)
    public void onPolicyDecision(PolicyDecisionEvent event) {
        PolicyAuditLog auditLog = new PolicyAuditLog();
        auditLog.setUserId(event.getUserId());
        auditLog.setDecision(event.getDecision().decision().name());
        auditLog.setCompositeScore(event.getDecision().compositeScore());
        auditLog.setSignalBreakdown(event.getDecision().signalBreakdown());
        auditLog.setReasons(event.getDecision().reasons());
        auditLog.setIpAddress(event.getIpAddress());
        auditLog.setTargetResource(event.getTargetResource());
        auditLog.setEvaluatedAt(LocalDateTime.now());
        repository.save(auditLog);
    }
}
