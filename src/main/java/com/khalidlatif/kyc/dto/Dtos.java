package com.khalidlatif.kyc.dto;
import com.khalidlatif.kyc.domain.*;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
public final class Dtos {
    private Dtos() {}
    public record CreateCaseRequest(
        @NotBlank @Size(max = 100) String externalReference,
        @NotBlank @Size(max = 150) String fullName,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 2, max = 2) String countryCode) {}
    public record AddDocumentRequest(
        @NotNull DocumentType documentType,
        @NotBlank String fileName,
        @NotBlank String contentType,
        @Positive long sizeBytes,
        @NotBlank @Pattern(regexp = "[a-fA-F0-9]{64}", message = "must be a SHA-256 hex digest") String checksumSha256) {}
    /** Simulated identity-provider webhook payload (Sumsub-style, demo provider only). */
    public record WebhookRequest(
        @NotBlank String externalReference,
        @NotBlank String providerReference,
        @NotNull CaseStatus status,
        String rejectionReason) {}
    public record CaseResponse(UUID id, String externalReference, String fullName, String email,
                               String countryCode, CaseStatus status, String providerReference,
                               String rejectionReason, Instant createdAt, Instant updatedAt) {
        public static CaseResponse from(VerificationCase c) {
            return new CaseResponse(c.getId(), c.getExternalReference(), c.getFullName(), c.getEmail(),
                c.getCountryCode(), c.getStatus(), c.getProviderReference(), c.getRejectionReason(),
                c.getCreatedAt(), c.getUpdatedAt());
        }
    }
    public record DocumentResponse(UUID id, DocumentType documentType, String fileName,
                                   String contentType, long sizeBytes, Instant uploadedAt) {
        public static DocumentResponse from(DocumentRecord d) {
            return new DocumentResponse(d.getId(), d.getDocumentType(), d.getFileName(),
                d.getContentType(), d.getSizeBytes(), d.getUploadedAt());
        }
    }
    public record AuditResponse(UUID id, String action, String details, Instant createdAt) {
        public static AuditResponse from(AuditLog a) {
            return new AuditResponse(a.getId(), a.getAction(), a.getDetails(), a.getCreatedAt());
        }
    }
    public record CaseDetailResponse(CaseResponse verificationCase, List<DocumentResponse> documents) {}
}
