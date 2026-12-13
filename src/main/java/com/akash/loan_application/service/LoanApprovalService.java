package com.akash.loan_application.service;

import com.akash.loan_application.dto.ApplicantProfile;
import com.akash.loan_application.dto.LoanApprovalDecision;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class LoanApprovalService {

    private static final int MINIMUM_AGE = 18;

    private static final BigDecimal MINIMUM_MONTHLY_INCOME = new BigDecimal("15000.00");

    private static final BigDecimal MAXIMUM_INCOME_MULTIPLIER = new BigDecimal("20");

    public LoanApprovalDecision evaluate(ApplicantProfile applicant, BigDecimal loanAmount) {

        if(applicant == null){
            return new LoanApprovalDecision(false, "Applicant information is missing.");
        }

        if (applicant.age() == null || applicant.age() < MINIMUM_AGE) {
            return new LoanApprovalDecision(false, "Applicant must be at least 18 years old.");
        }

        if (applicant.monthlyIncome() == null || applicant.monthlyIncome().compareTo(MINIMUM_MONTHLY_INCOME) < 0) {
            return new LoanApprovalDecision(false, "Monthly income is below the minimum requirement.");
        }

        if (loanAmount == null || loanAmount.signum() <= 0) {
            return new LoanApprovalDecision(false, "Loan amount must be greater than zero.");
        }

        BigDecimal maximumLoanAmount = applicant.monthlyIncome().multiply(MAXIMUM_INCOME_MULTIPLIER);

        if (loanAmount.compareTo(maximumLoanAmount) > 0) {
            return new LoanApprovalDecision(false, "Requested loan exceeds the eligibility limit.");
        }

        return new LoanApprovalDecision(true, "Applicant satisfies the illustrative eligibility rules.");
    }
}
