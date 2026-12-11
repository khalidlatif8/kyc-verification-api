package com.khalidlatif.kyc.domain;
import java.util.Map;
import java.util.Set;
/** KYC case lifecycle. Only the transitions listed here are legal. */
public enum CaseStatus {
    PENDING, DOCUMENTS_UPLOADED, IN_REVIEW, APPROVED, REJECTED;
    private static final Map<CaseStatus, Set<CaseStatus>> ALLOWED = Map.of(
        PENDING, Set.of(DOCUMENTS_UPLOADED),
        DOCUMENTS_UPLOADED, Set.of(IN_REVIEW),
        IN_REVIEW, Set.of(APPROVED, REJECTED),
        APPROVED, Set.of(),
        REJECTED, Set.of(DOCUMENTS_UPLOADED));
    public boolean canTransitionTo(CaseStatus next) { return ALLOWED.getOrDefault(this, Set.of()).contains(next); }
    public boolean isTerminal() { return this == APPROVED; }
}
