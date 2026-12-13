package com.akash.loan_application.service.impl;

import com.akash.loan_application.dto.ApplicantProfile;
import com.akash.loan_application.dto.LoanApprovalDecision;
import com.akash.loan_application.service.LoanApprovalService;
import com.akash.loan_application.dto.LoanEvaluationResponseDTO;
import com.akash.loan_application.entity.LoanApplication;
import com.akash.loan_application.dto.LoanRequestDTO;
import com.akash.loan_application.dto.LoanResponseDTO;
import com.akash.loan_application.entity.LoanStatus;
import com.akash.loan_application.exception.LoanAlreadyEvaluatedException;
import com.akash.loan_application.exception.LoanNotFoundException;
import com.akash.loan_application.mapper.LoanMapper;
import com.akash.loan_application.repository.LoanApplicationRepository;
import com.akash.loan_application.client.UserModuleApi;
import com.akash.loan_application.dto.UserProfile;

import com.akash.loan_application.service.LoanService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LoanServiceImpl implements LoanService {

    private final LoanApplicationRepository loanRepository;
    private final UserModuleApi userModuleApi;
    private final LoanApprovalService loanApprovalService;
    private final LoanMapper loanMapper;

    public LoanServiceImpl(LoanApplicationRepository loanRepository, UserModuleApi userModuleApi, LoanApprovalService loanApprovalService, LoanMapper loanMapper) {
        this.loanRepository = loanRepository;
        this.userModuleApi = userModuleApi;
        this.loanApprovalService = loanApprovalService;
        this.loanMapper = loanMapper;
    }

    @Override
    public LoanResponseDTO createLoan(LoanRequestDTO requestDTO) {

        userModuleApi.getUserProfile(requestDTO.userId());

        LoanApplication loan = loanMapper.toEntity(requestDTO);

        LoanApplication savedLoan = loanRepository.save(loan);

        return loanMapper.toResponse(savedLoan);
    }

    @Override
    public LoanResponseDTO getLoanById(Long id) {
        LoanApplication loan = loanRepository.findById(id)
                .orElseThrow(() -> new LoanNotFoundException("Loan application not found: " + id));

        return loanMapper.toResponse(loan);
    }

    @Override
    public List<LoanResponseDTO> getLoansByUserId(Long userId) {

        userModuleApi.getUserProfile(userId);

        return loanMapper.toResponseList(loanRepository.findByUserIdOrderByApplicationDateDesc(userId));
    }

    @Override
    public LoanEvaluationResponseDTO evaluateLoan(Long loanId) {

        LoanApplication loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new LoanNotFoundException("Loan application not found with ID: " + loanId));

        if(loan.getStatus() != LoanStatus.PENDING){
            throw new LoanAlreadyEvaluatedException("This loan application has already been evaluated.");
        }

        UserProfile user = userModuleApi.getUserProfile(loan.getUserId());

        ApplicantProfile applicant = loanMapper.toApplicant(user);

        LoanApprovalDecision decision = loanApprovalService.evaluate(applicant, loan.getLoanAmount());

        LoanStatus newStatus = decision.approved() ? LoanStatus.APPROVED : LoanStatus.REJECTED;

        loan.setStatus(newStatus);

        loanRepository.save(loan);

        return new LoanEvaluationResponseDTO(loan.getId(), loan.getStatus(), decision.approved(), decision.reason());
    }
}
