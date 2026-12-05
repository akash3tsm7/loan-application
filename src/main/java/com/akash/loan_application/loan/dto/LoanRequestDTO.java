package com.akash.loan_application.loan.dto;

import com.akash.loan_application.loan.entity.LoanType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record LoanRequestDTO(
        @NotNull(message = "User ID is required")
        @Positive(message = "User ID must be positive")
        Long userId,

        @NotNull(message = "Loan amount is required")
        @DecimalMin(value = "1.00", message = "Loan amount must be at least 1")
        @Digits(integer = 13, fraction = 2, message = "Loan amount can have at most 13 digits and 2 decimal places")
        BigDecimal loanAmount,

        @NotNull(message = "Loan type is required")
        LoanType loanType
) {}