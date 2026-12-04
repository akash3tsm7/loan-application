package com.akash.loan_application.loan.domain;

public record LoanApprovalDecision (
        boolean approved,
        String reason
){}

