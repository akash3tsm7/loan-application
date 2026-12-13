package com.akash.loan_application.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "loan_applications")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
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
    @Setter
    private LoanStatus status;

    @Column(name = "application_date", nullable = false)
    private LocalDateTime applicationDate;

    @Builder
    public LoanApplication(Long userId, BigDecimal loanAmount, LoanType loanType) {
        this.userId = userId;
        this.loanAmount = loanAmount;
        this.loanType = loanType;
        this.status = LoanStatus.PENDING;
        this.applicationDate = LocalDateTime.now();
    }
}
