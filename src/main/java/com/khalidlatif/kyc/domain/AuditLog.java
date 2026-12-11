package com.khalidlatif.kyc.domain;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
@Entity
@Table(name = "audit_log")
public class AuditLog {
    @Id private UUID id;
    @Column(name = "case_id", nullable = false) private UUID caseId;
    @Column(nullable = false) private String action;
    @Column(nullable = false, length = 1000) private String details;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    protected AuditLog() {}
    public AuditLog(UUID caseId, String action, String details) {
        this.id = UUID.randomUUID(); this.caseId = caseId; this.action = action;
        this.details = details; this.createdAt = Instant.now();
    }
    public UUID getId() { return id; }
    public UUID getCaseId() { return caseId; }
    public String getAction() { return action; }
    public String getDetails() { return details; }
    public Instant getCreatedAt() { return createdAt; }
}
