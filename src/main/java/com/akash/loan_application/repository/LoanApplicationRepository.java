package com.akash.loan_application.repository;

import com.akash.loan_application.entity.LoanApplication;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoanApplicationRepository extends JpaRepository<LoanApplication, Long> {

    List<LoanApplication> findByUserIdOrderByApplicationDateDesc(Long userId);
}
