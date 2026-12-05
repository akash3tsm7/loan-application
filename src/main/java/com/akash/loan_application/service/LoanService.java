package com.akash.loan_application.service;

import com.akash.loan_application.dto.LoanEvaluationResponseDTO;
import com.akash.loan_application.dto.LoanRequestDTO;
import com.akash.loan_application.dto.LoanResponseDTO;

import java.util.List;

public interface LoanService {

    LoanResponseDTO createLoan(LoanRequestDTO request);

    LoanResponseDTO getLoanById(Long id);

    List<LoanResponseDTO> getLoansByUserId(Long userId);

    LoanEvaluationResponseDTO evaluateLoan(Long loanId);
}
