package com.khalidlatif.kyc.domain;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
/** Document metadata only — file bytes would live in object storage (e.g. S3) in production. */
@Entity
@Table(name = "document_record")
public class DocumentRecord {
    @Id private UUID id;
    @Column(name = "case_id", nullable = false) private UUID caseId;
    @Enumerated(EnumType.STRING) @Column(name = "document_type", nullable = false) private DocumentType documentType;
    @Column(name = "file_name", nullable = false) private String fileName;
    @Column(name = "content_type", nullable = false) private String contentType;
    @Column(name = "size_bytes", nullable = false) private long sizeBytes;
    @Column(name = "checksum_sha256", nullable = false, length = 64) private String checksumSha256;
    @Column(name = "uploaded_at", nullable = false) private Instant uploadedAt;
    protected DocumentRecord() {}
    public DocumentRecord(UUID caseId, DocumentType type, String fileName, String contentType, long sizeBytes, String checksum) {
        this.id = UUID.randomUUID(); this.caseId = caseId; this.documentType = type;
        this.fileName = fileName; this.contentType = contentType; this.sizeBytes = sizeBytes;
        this.checksumSha256 = checksum; this.uploadedAt = Instant.now();
    }
    public UUID getId() { return id; }
    public UUID getCaseId() { return caseId; }
    public DocumentType getDocumentType() { return documentType; }
    public String getFileName() { return fileName; }
    public String getContentType() { return contentType; }
    public long getSizeBytes() { return sizeBytes; }
    public String getChecksumSha256() { return checksumSha256; }
    public Instant getUploadedAt() { return uploadedAt; }
}
