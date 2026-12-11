CREATE TABLE verification_case (
    id UUID PRIMARY KEY,
    external_reference VARCHAR(100) NOT NULL UNIQUE,
    full_name VARCHAR(150) NOT NULL,
    email VARCHAR(200) NOT NULL,
    country_code VARCHAR(2) NOT NULL,
    status VARCHAR(30) NOT NULL,
    provider_reference VARCHAR(100),
    rejection_reason VARCHAR(500),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);
CREATE TABLE document_record (
    id UUID PRIMARY KEY,
    case_id UUID NOT NULL REFERENCES verification_case(id),
    document_type VARCHAR(40) NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    content_type VARCHAR(100) NOT NULL,
    size_bytes BIGINT NOT NULL,
    checksum_sha256 VARCHAR(64) NOT NULL,
    uploaded_at TIMESTAMPTZ NOT NULL
);
CREATE TABLE audit_log (
    id UUID PRIMARY KEY,
    case_id UUID NOT NULL REFERENCES verification_case(id),
    action VARCHAR(60) NOT NULL,
    details VARCHAR(1000) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);
CREATE INDEX idx_case_status ON verification_case(status);
CREATE INDEX idx_document_case ON document_record(case_id);
CREATE INDEX idx_audit_case ON audit_log(case_id);
