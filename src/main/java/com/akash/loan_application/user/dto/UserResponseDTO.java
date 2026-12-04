package com.akash.loan_application.user.dto;

import java.math.BigDecimal;

public class UserResponseDTO {

    private Long id;
    private String name;
    private String email;
    private String phone;
    private Integer age;
    private BigDecimal monthlyIncome;

    public UserResponseDTO(Long id, String name, String email, String phone, Integer age, BigDecimal monthlyIncome) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.age = age;
        this.monthlyIncome = monthlyIncome;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public Integer getAge() {
        return age;
    }

    public BigDecimal getMonthlyIncome() {
        return monthlyIncome;
    }
}
