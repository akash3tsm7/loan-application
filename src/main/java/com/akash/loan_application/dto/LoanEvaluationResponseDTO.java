package com.akash.loan_application.dto;

import com.akash.loan_application.entity.LoanStatus;

public record LoanEvaluationResponseDTO(
        Long loanId,
        LoanStatus status,
        boolean approved,
        String reason
) {
}