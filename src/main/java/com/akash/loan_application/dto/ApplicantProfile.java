package com.akash.loan_application.dto;

import java.math.BigDecimal;

public record ApplicantProfile (
    Integer age,
    BigDecimal monthlyIncome
){}
