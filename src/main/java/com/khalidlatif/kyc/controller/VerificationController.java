package com.khalidlatif.kyc.controller;
import com.khalidlatif.kyc.domain.CaseStatus;
import com.khalidlatif.kyc.dto.Dtos;
import com.khalidlatif.kyc.service.VerificationService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;
@RestController
@RequestMapping("/api")
public class VerificationController {
    private final VerificationService service;
    public VerificationController(VerificationService service) { this.service = service; }
    @PostMapping("/cases")
    ResponseEntity<Dtos.CaseResponse> create(@Valid @RequestBody Dtos.CreateCaseRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(Dtos.CaseResponse.from(service.createCase(req)));
    }
    @GetMapping("/cases")
    Page<Dtos.CaseResponse> list(@RequestParam(required = false) CaseStatus status,
                                 @PageableDefault(size = 20) Pageable pageable) {
        return service.listCases(status, pageable).map(Dtos.CaseResponse::from);
    }
    @GetMapping("/cases/{id}")
    Dtos.CaseDetailResponse get(@PathVariable UUID id) {
        return new Dtos.CaseDetailResponse(Dtos.CaseResponse.from(service.getCase(id)),
            service.documentsOf(id).stream().map(Dtos.DocumentResponse::from).toList());
    }
    @PostMapping("/cases/{id}/documents")
    ResponseEntity<Dtos.DocumentResponse> addDocument(@PathVariable UUID id, @Valid @RequestBody Dtos.AddDocumentRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(Dtos.DocumentResponse.from(service.addDocument(id, req)));
    }
    @PostMapping("/cases/{id}/submit")
    Dtos.CaseResponse submit(@PathVariable UUID id) { return Dtos.CaseResponse.from(service.submitForReview(id)); }
    @GetMapping("/cases/{id}/audit-log")
    List<Dtos.AuditResponse> auditLog(@PathVariable UUID id) {
        return service.auditOf(id).stream().map(Dtos.AuditResponse::from).toList();
    }
    /** Simulated identity-provider callback. Requires X-Webhook-Secret header. */
    @PostMapping("/webhooks/provider")
    Dtos.CaseResponse webhook(@Valid @RequestBody Dtos.WebhookRequest req) {
        return Dtos.CaseResponse.from(service.handleWebhook(req));
    }
}
