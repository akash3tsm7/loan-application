package com.akash.loan_application.user.api;

import java.math.BigDecimal;

public record UserProfile(
        Long userId,
        Integer age,
        BigDecimal monthlyIncome
){}
