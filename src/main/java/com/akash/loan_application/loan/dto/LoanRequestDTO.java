package com.akash.loan_application.loan.dto;

import com.akash.loan_application.loan.entity.LoanType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public class LoanRequestDTO {

    @NotNull(message = "User ID is required")
    @Positive(message = "User ID must be positive")
    private Long userId;

    @NotNull(message = "Loan amount is required")
    @DecimalMin(value = "1.00", message = "Loan amount must be at least 1")
    private BigDecimal loanAmount;

    @NotNull(message = "Loan type is required")
    private LoanType loanType;

    public Long getUserId() {
        return userId;
    }

    public BigDecimal getLoanAmount() {
        return loanAmount;
    }

    public LoanType getLoanType() {
        return loanType;
    }
}
