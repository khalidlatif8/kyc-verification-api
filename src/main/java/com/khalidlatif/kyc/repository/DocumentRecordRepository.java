package com.khalidlatif.kyc.repository;
import com.khalidlatif.kyc.domain.DocumentRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;
public interface DocumentRecordRepository extends JpaRepository<DocumentRecord, UUID> {
    List<DocumentRecord> findByCaseIdOrderByUploadedAtAsc(UUID caseId);
}
