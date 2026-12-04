package com.akash.loan_application.loan.dto;

import com.akash.loan_application.loan.entity.LoanStatus;

public record LoanEvaluationResponseDTO(
        Long loanId,
        LoanStatus status,
        boolean approved,
        String reason
) {
}