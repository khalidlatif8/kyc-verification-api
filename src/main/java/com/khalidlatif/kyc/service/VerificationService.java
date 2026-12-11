package com.khalidlatif.kyc.service;
import com.khalidlatif.kyc.domain.*;
import com.khalidlatif.kyc.dto.Dtos;
import com.khalidlatif.kyc.exception.ApiExceptions;
import com.khalidlatif.kyc.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;
@Service
@Transactional
public class VerificationService {
    private final VerificationCaseRepository cases;
    private final DocumentRecordRepository documents;
    private final AuditLogRepository audit;
    public VerificationService(VerificationCaseRepository cases, DocumentRecordRepository documents, AuditLogRepository audit) {
        this.cases = cases; this.documents = documents; this.audit = audit;
    }
    public VerificationCase createCase(Dtos.CreateCaseRequest req) {
        if (cases.existsByExternalReference(req.externalReference())) {
            throw new ApiExceptions.Conflict("Case already exists for externalReference: " + req.externalReference());
        }
        VerificationCase c = cases.save(new VerificationCase(req.externalReference(), req.fullName(), req.email(), req.countryCode()));
        log(c, "CASE_CREATED", "Verification case created in status PENDING");
        return c;
    }
    @Transactional(readOnly = true)
    public VerificationCase getCase(UUID id) {
        return cases.findById(id).orElseThrow(() -> new ApiExceptions.NotFound("Case not found: " + id));
    }
    @Transactional(readOnly = true)
    public Page<VerificationCase> listCases(CaseStatus status, Pageable pageable) {
        return status == null ? cases.findAll(pageable) : cases.findByStatus(status, pageable);
    }
    public DocumentRecord addDocument(UUID caseId, Dtos.AddDocumentRequest req) {
        VerificationCase c = getCase(caseId);
        if (c.getStatus() == CaseStatus.APPROVED || c.getStatus() == CaseStatus.IN_REVIEW) {
            throw new ApiExceptions.IllegalTransition("Cannot add documents while case is " + c.getStatus());
        }
        DocumentRecord doc = documents.save(new DocumentRecord(caseId, req.documentType(), req.fileName(),
            req.contentType(), req.sizeBytes(), req.checksumSha256().toLowerCase()));
        if (c.getStatus() == CaseStatus.PENDING || c.getStatus() == CaseStatus.REJECTED) {
            transition(c, CaseStatus.DOCUMENTS_UPLOADED);
            c.setRejectionReason(null);
        }
        log(c, "DOCUMENT_UPLOADED", req.documentType() + " document metadata recorded: " + req.fileName());
        return doc;
    }
    public VerificationCase submitForReview(UUID caseId) {
        VerificationCase c = getCase(caseId);
        transition(c, CaseStatus.IN_REVIEW);
        log(c, "SUBMITTED_FOR_REVIEW", "Case submitted to identity provider for review");
        return c;
    }
    /** Handles a (simulated) provider webhook. Idempotent for repeated terminal callbacks. */
    public VerificationCase handleWebhook(Dtos.WebhookRequest req) {
        VerificationCase c = cases.findByExternalReference(req.externalReference())
            .orElseThrow(() -> new ApiExceptions.NotFound("Case not found for externalReference: " + req.externalReference()));
        if (req.status() != CaseStatus.APPROVED && req.status() != CaseStatus.REJECTED) {
            throw new ApiExceptions.IllegalTransition("Webhook may only set APPROVED or REJECTED, not " + req.status());
        }
        if (c.getStatus() == req.status()) {
            log(c, "WEBHOOK_DUPLICATE_IGNORED", "Duplicate provider callback for status " + req.status());
            return c;
        }
        transition(c, req.status());
        c.setProviderReference(req.providerReference());
        c.setRejectionReason(req.status() == CaseStatus.REJECTED ? req.rejectionReason() : null);
        log(c, "PROVIDER_WEBHOOK", "Provider set status to " + req.status());
        return c;
    }
    @Transactional(readOnly = true)
    public List<DocumentRecord> documentsOf(UUID caseId) { getCase(caseId); return documents.findByCaseIdOrderByUploadedAtAsc(caseId); }
    @Transactional(readOnly = true)
    public List<AuditLog> auditOf(UUID caseId) { getCase(caseId); return audit.findByCaseIdOrderByCreatedAtAsc(caseId); }
    private void transition(VerificationCase c, CaseStatus next) {
        if (!c.getStatus().canTransitionTo(next)) {
            throw new ApiExceptions.IllegalTransition("Illegal status transition: " + c.getStatus() + " -> " + next);
        }
        c.setStatus(next);
    }
    private void log(VerificationCase c, String action, String details) {
        audit.save(new AuditLog(c.getId(), action, details));
    }
}
