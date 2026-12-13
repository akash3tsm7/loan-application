package com.akash.loan_application.domain;

import com.akash.loan_application.dto.ApplicantProfile;
import com.akash.loan_application.dto.LoanApprovalDecision;
import com.akash.loan_application.service.LoanApprovalService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Pure unit test: the domain service has no Spring, DB or HTTP dependency. */
class LoanApprovalServiceTest {

    private final LoanApprovalService service = new LoanApprovalService();

    private static BigDecimal bd(String value) {
        return new BigDecimal(value);
    }

    @Test
    void approvesEligibleApplicant() {
        LoanApprovalDecision decision = service.evaluate(new ApplicantProfile(25, bd("50000")), bd("500000"));

        assertTrue(decision.approved());
    }

    @Test
    void approvesWhenAmountIsExactlyTwentyTimesIncome() {
        LoanApprovalDecision decision = service.evaluate(new ApplicantProfile(25, bd("50000")), bd("1000000"));

        assertTrue(decision.approved());
    }

    @Test
    void rejectsWhenAmountIsJustAboveTwentyTimesIncome() {
        LoanApprovalDecision decision = service.evaluate(new ApplicantProfile(25, bd("50000")), bd("1000000.01"));

        assertFalse(decision.approved());
        assertEquals("Requested loan exceeds the eligibility limit.", decision.reason());
    }

    @Test
    void rejectsApplicantUnder18() {
        LoanApprovalDecision decision = service.evaluate(new ApplicantProfile(17, bd("50000")), bd("1000"));

        assertFalse(decision.approved());
        assertEquals("Applicant must be at least 18 years old.", decision.reason());
    }

    @Test
    void approvesApplicantWhoIsExactly18() {
        assertTrue(service.evaluate(new ApplicantProfile(18, bd("50000")), bd("1000")).approved());
    }

    @Test
    void rejectsIncomeBelowMinimum() {
        LoanApprovalDecision decision = service.evaluate(new ApplicantProfile(30, bd("14999.99")), bd("1000"));

        assertFalse(decision.approved());
        assertEquals("Monthly income is below the minimum requirement.", decision.reason());
    }

    @Test
    void approvesIncomeExactlyAtMinimum() {
        assertTrue(service.evaluate(new ApplicantProfile(30, bd("15000.00")), bd("100000")).approved());
    }

    @Test
    void rejectsNonPositiveLoanAmount() {
        LoanApprovalDecision decision = service.evaluate(new ApplicantProfile(30, bd("50000")), BigDecimal.ZERO);

        assertFalse(decision.approved());
        assertEquals("Loan amount must be greater than zero.", decision.reason());
    }

    @Test
    void rejectsMissingApplicantData() {
        assertFalse(service.evaluate(null, bd("1000")).approved());
        assertFalse(service.evaluate(new ApplicantProfile(null, bd("50000")), bd("1000")).approved());
        assertFalse(service.evaluate(new ApplicantProfile(30, null), bd("1000")).approved());
    }

    @Test
    void ageRuleIsCheckedBeforeIncomeRule() {
        LoanApprovalDecision decision = service.evaluate(new ApplicantProfile(16, bd("100")), bd("1000"));

        assertEquals("Applicant must be at least 18 years old.", decision.reason());
    }
}
