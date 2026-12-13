package com.akash.loan_application.dto;

import com.akash.loan_application.entity.LoanType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

@Schema(description = "Payload to apply for a loan")
public record LoanRequestDTO(

        @Schema(description = "Id of an existing user in user-service", example = "1")
        @NotNull(message = "User ID is required")
        @Positive(message = "User ID must be positive")
        Long userId,

        @Schema(description = "Requested amount, at most 13 digits and 2 decimals", example = "500000")
        @NotNull(message = "Loan amount is required")
        @DecimalMin(value = "1.00", message = "Loan amount must be at least 1")
        @Digits(integer = 13, fraction = 2, message = "Loan amount can have at most 13 digits and 2 decimal places")
        BigDecimal loanAmount,

        @Schema(description = "Kind of loan", example = "PERSONAL")
        @NotNull(message = "Loan type is required")
        LoanType loanType
) {}