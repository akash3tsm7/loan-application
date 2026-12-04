package com.akash.loan_application.loan.dto;

import com.akash.loan_application.loan.entity.LoanStatus;
import com.akash.loan_application.loan.entity.LoanType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class LoanResponseDTO {

    private Long id;
    private Long userId;
    private BigDecimal loanAmount;
    private LoanType loanType;
    private LoanStatus status;
    private LocalDateTime applicationDate;

    public LoanResponseDTO(Long id, Long userId, BigDecimal loanAmount, LoanType loanType, LoanStatus status, LocalDateTime applicationDate) {
        this.id = id;
        this.userId = userId;
        this.loanAmount = loanAmount;
        this.loanType = loanType;
        this.status = status;
        this.applicationDate = applicationDate;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public BigDecimal getLoanAmount() {
        return loanAmount;
    }

    public LoanType getLoanType() {
        return loanType;
    }

    public LoanStatus getStatus() {
        return status;
    }

    public LocalDateTime getApplicationDate() {
        return applicationDate;
    }
}
