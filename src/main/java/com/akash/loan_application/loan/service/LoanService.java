package com.akash.loan_application.loan.service;

import com.akash.loan_application.loan.domain.ApplicantProfile;
import com.akash.loan_application.loan.domain.LoanApprovalDecision;
import com.akash.loan_application.loan.domain.LoanApprovalService;
import com.akash.loan_application.loan.dto.LoanEvaluationResponseDTO;
import com.akash.loan_application.loan.entity.LoanApplication;
import com.akash.loan_application.loan.dto.LoanRequestDTO;
import com.akash.loan_application.loan.dto.LoanResponseDTO;
import com.akash.loan_application.loan.entity.LoanStatus;
import com.akash.loan_application.loan.exception.LoanAlreadyEvaluatedException;
import com.akash.loan_application.loan.exception.LoanNotFoundException;
import com.akash.loan_application.loan.repository.LoanApplicationRepository;
import com.akash.loan_application.user.api.UserModuleApi;
import com.akash.loan_application.user.api.UserProfile;
import com.akash.loan_application.user.dto.UserResponseDTO;
import com.akash.loan_application.user.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LoanService {

    private final LoanApplicationRepository loanRepository;
    private final UserModuleApi userModuleApi;
    private final LoanApprovalService loanApprovalService;

    public LoanService(LoanApplicationRepository loanRepository, UserModuleApi userModuleApi, LoanApprovalService loanApprovalService) {
        this.loanRepository = loanRepository;
        this.userModuleApi = userModuleApi;
        this.loanApprovalService = loanApprovalService;

    }

    @Transactional
    public LoanResponseDTO createLoan(LoanRequestDTO requestDTO) {

        userModuleApi.getUserProfile(requestDTO.getUserId());

        LoanApplication loan = new LoanApplication(requestDTO.getUserId(), requestDTO.getLoanAmount(), requestDTO.getLoanType());

        LoanApplication savedLoan = loanRepository.save(loan);

        return convertToDTO(savedLoan);
    }

    @Transactional
    public LoanResponseDTO getLoanById(Long id) {
        LoanApplication loan = loanRepository.findById(id)
                .orElseThrow(() -> new LoanNotFoundException("Loan application not found: " + id));

        return convertToDTO(loan);
    }

    @Transactional(readOnly = true)
    public List<LoanResponseDTO> getLoansByUserId(Long userId) {

        userModuleApi.getUserProfile(userId);

        return loanRepository
                .findByUserIdOrderByApplicationDateDesc(userId)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Transactional
    public LoanEvaluationResponseDTO evaluateLoan(Long loanId) {

        LoanApplication loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new LoanNotFoundException("Loan application not found with ID: " + loanId));

        if(loan.getStatus() != LoanStatus.PENDING){
            throw new LoanAlreadyEvaluatedException("This loan application has already been evaluated.");
        }

        UserProfile user = userModuleApi.getUserProfile(loan.getUserId());

        ApplicantProfile applicant = new ApplicantProfile(user.age(), user.monthlyIncome());

        LoanApprovalDecision decision = loanApprovalService.evaluate(applicant, loan.getLoanAmount());

        LoanStatus newStatus = decision.approved() ? LoanStatus.APPROVED : LoanStatus.REJECTED;

        loan.setStatus(newStatus);

        loanRepository.save(loan);

        return new LoanEvaluationResponseDTO(loan.getId(), loan.getStatus(), decision.approved(), decision.reason());

    }

    private LoanResponseDTO convertToDTO(LoanApplication loan) {

        return new LoanResponseDTO(loan.getId(), loan.getUserId(), loan.getLoanAmount(), loan.getLoanType(), loan.getStatus(), loan.getApplicationDate());
    }

}
