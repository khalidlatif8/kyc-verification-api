package com.khalidlatif.kyc.repository;
import com.khalidlatif.kyc.domain.CaseStatus;
import com.khalidlatif.kyc.domain.VerificationCase;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;
public interface VerificationCaseRepository extends JpaRepository<VerificationCase, UUID> {
    Optional<VerificationCase> findByExternalReference(String externalReference);
    boolean existsByExternalReference(String externalReference);
    Page<VerificationCase> findByStatus(CaseStatus status, Pageable pageable);
}
