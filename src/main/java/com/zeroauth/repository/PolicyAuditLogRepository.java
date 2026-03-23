package com.zeroauth.repository;

import com.zeroauth.model.PolicyAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PolicyAuditLogRepository extends JpaRepository<PolicyAuditLog, UUID> {
    List<PolicyAuditLog> findTop10ByUserIdOrderByEvaluatedAtDesc(String userId);
    Optional<PolicyAuditLog> findByIdAndUserId(UUID id, String userId);
}
