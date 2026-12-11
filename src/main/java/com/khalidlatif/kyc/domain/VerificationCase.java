package com.khalidlatif.kyc.domain;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
@Entity
@Table(name = "verification_case")
public class VerificationCase {
    @Id private UUID id;
    @Column(name = "external_reference", nullable = false, unique = true) private String externalReference;
    @Column(name = "full_name", nullable = false) private String fullName;
    @Column(nullable = false) private String email;
    @Column(name = "country_code", nullable = false, length = 2) private String countryCode;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private CaseStatus status;
    @Column(name = "provider_reference") private String providerReference;
    @Column(name = "rejection_reason") private String rejectionReason;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;
    protected VerificationCase() {}
    public VerificationCase(String externalReference, String fullName, String email, String countryCode) {
        this.id = UUID.randomUUID(); this.externalReference = externalReference;
        this.fullName = fullName; this.email = email; this.countryCode = countryCode.toUpperCase();
        this.status = CaseStatus.PENDING; this.createdAt = Instant.now(); this.updatedAt = this.createdAt;
    }
    public UUID getId() { return id; }
    public String getExternalReference() { return externalReference; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getCountryCode() { return countryCode; }
    public CaseStatus getStatus() { return status; }
    public String getProviderReference() { return providerReference; }
    public String getRejectionReason() { return rejectionReason; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setStatus(CaseStatus status) { this.status = status; touch(); }
    public void setProviderReference(String v) { this.providerReference = v; touch(); }
    public void setRejectionReason(String v) { this.rejectionReason = v; touch(); }
    private void touch() { this.updatedAt = Instant.now(); }
}
