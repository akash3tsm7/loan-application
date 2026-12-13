package com.akash.loan_application.dto;

public record LoanApprovalDecision (
        boolean approved,
        String reason
){}

