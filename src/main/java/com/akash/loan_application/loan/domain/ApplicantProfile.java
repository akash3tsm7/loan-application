package com.akash.loan_application.loan.domain;

import java.math.BigDecimal;

public record ApplicantProfile (
    Integer age,
    BigDecimal monthlyIncome
){}
