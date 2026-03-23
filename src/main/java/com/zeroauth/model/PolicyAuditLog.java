package com.zeroauth.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "policy_audit_log")
@Data
@NoArgsConstructor
public class PolicyAuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;
    
    private String userId;
    private String decision;
    private double compositeScore;
    
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Double> signalBreakdown;
    
    @Column(columnDefinition = "TEXT[]")
    private List<String> reasons;
    
    private String ipAddress;
    private String targetResource;
    
    private LocalDateTime evaluatedAt = LocalDateTime.now();
}
