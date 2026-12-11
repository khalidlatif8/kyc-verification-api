package com.khalidlatif.kyc;

import com.khalidlatif.kyc.domain.CaseStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CaseStatusTest {
    @Test
    void happyPathTransitionsAreLegal() {
        assertTrue(CaseStatus.PENDING.canTransitionTo(CaseStatus.DOCUMENTS_UPLOADED));
        assertTrue(CaseStatus.DOCUMENTS_UPLOADED.canTransitionTo(CaseStatus.IN_REVIEW));
        assertTrue(CaseStatus.IN_REVIEW.canTransitionTo(CaseStatus.APPROVED));
        assertTrue(CaseStatus.IN_REVIEW.canTransitionTo(CaseStatus.REJECTED));
        assertTrue(CaseStatus.REJECTED.canTransitionTo(CaseStatus.DOCUMENTS_UPLOADED));
    }

    @Test
    void skippingStepsIsIllegal() {
        assertFalse(CaseStatus.PENDING.canTransitionTo(CaseStatus.APPROVED));
        assertFalse(CaseStatus.PENDING.canTransitionTo(CaseStatus.IN_REVIEW));
        assertFalse(CaseStatus.APPROVED.canTransitionTo(CaseStatus.PENDING));
    }
}
