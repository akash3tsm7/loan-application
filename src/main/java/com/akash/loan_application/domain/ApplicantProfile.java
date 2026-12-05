package com.akash.loan_application.domain;

import java.math.BigDecimal;

public record ApplicantProfile (
    Integer age,
    BigDecimal monthlyIncome
){}
