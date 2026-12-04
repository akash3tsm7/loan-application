package com.akash.loan_application.loan.repository;

import com.akash.loan_application.loan.entity.LoanApplication;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoanApplicationRepository extends JpaRepository<LoanApplication, Long> {

    List<LoanApplication> findByUserIdOrderByApplicationDateDesc(Long userId);
}
