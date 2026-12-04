package com.akash.loan_application.loan.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "loan_applications")
public class LoanApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "loan_amount", nullable = false,
            precision = 15, scale = 2)
    private BigDecimal loanAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "loan_type", nullable = false, length = 30)
    private LoanType loanType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LoanStatus status;

    @Column(name = "application_date", nullable = false)
    private LocalDateTime applicationDate;

    protected LoanApplication() {
    }

    public LoanApplication(Long userId, BigDecimal loanAmount, LoanType loanType) {
        this.userId = userId;
        this.loanAmount = loanAmount;
        this.loanType = loanType;
        this.status = LoanStatus.PENDING;
        this.applicationDate = LocalDateTime.now();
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

    public void setStatus(LoanStatus status) {
        this.status = status;
    }
}
