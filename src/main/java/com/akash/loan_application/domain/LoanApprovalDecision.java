package com.akash.loan_application.domain;

public record LoanApprovalDecision (
        boolean approved,
        String reason
){}

