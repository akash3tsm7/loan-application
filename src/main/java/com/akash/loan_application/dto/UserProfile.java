package com.akash.loan_application.dto;

import java.math.BigDecimal;

public record UserProfile(
        Long userId,
        Integer age,
        BigDecimal monthlyIncome
){}
