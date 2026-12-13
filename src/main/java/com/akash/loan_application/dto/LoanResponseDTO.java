package com.akash.loan_application.dto;

import com.akash.loan_application.entity.LoanStatus;
import com.akash.loan_application.entity.LoanType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
@Schema(description = "A stored loan application")
public class LoanResponseDTO {

    @Schema(example = "1")
    private Long id;

    @Schema(example = "1")
    private Long userId;

    @Schema(example = "500000.00")
    private BigDecimal loanAmount;

    private LoanType loanType;

    @Schema(description = "PENDING until evaluated, then APPROVED or REJECTED")
    private LoanStatus status;

    private LocalDateTime applicationDate;
}
