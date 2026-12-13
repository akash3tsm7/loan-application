package com.akash.loan_application.service.impl;

import com.akash.loan_application.client.UserModuleApi;
import com.akash.loan_application.service.LoanApprovalService;
import com.akash.loan_application.dto.LoanEvaluationResponseDTO;
import com.akash.loan_application.dto.LoanRequestDTO;
import com.akash.loan_application.dto.LoanResponseDTO;
import com.akash.loan_application.dto.UserProfile;
import com.akash.loan_application.entity.LoanApplication;
import com.akash.loan_application.entity.LoanStatus;
import com.akash.loan_application.entity.LoanType;
import com.akash.loan_application.exception.ApplicantNotFoundException;
import com.akash.loan_application.exception.LoanAlreadyEvaluatedException;
import com.akash.loan_application.exception.LoanNotFoundException;
import com.akash.loan_application.mapper.LoanMapper;
import com.akash.loan_application.repository.LoanApplicationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Service logic with Mockito: repository and user-service client are mocked, approval rules are real. */
@ExtendWith(MockitoExtension.class)
class LoanServiceImplTest {

    @Mock
    private LoanApplicationRepository loanRepository;

    @Mock
    private UserModuleApi userModuleApi;

    private LoanServiceImpl loanService;

    @BeforeEach
    void setUp() {
        loanService = new LoanServiceImpl(loanRepository, userModuleApi, new LoanApprovalService(), Mappers.getMapper(LoanMapper.class));
    }

    private static BigDecimal bd(String value) {
        return new BigDecimal(value);
    }

    private static LoanApplication loan(long userId, String amount, LoanType type) {
        return LoanApplication.builder().userId(userId).loanAmount(bd(amount)).loanType(type).build();
    }

    @Test
    void createLoan_validatesUserThenSavesPendingLoan() {
        when(userModuleApi.getUserProfile(1L)).thenReturn(new UserProfile(1L, 25, bd("50000")));
        when(loanRepository.save(any(LoanApplication.class))).thenAnswer(inv -> inv.getArgument(0));

        LoanResponseDTO response = loanService.createLoan(new LoanRequestDTO(1L, bd("500000"), LoanType.PERSONAL));

        assertEquals(LoanStatus.PENDING, response.getStatus());
        assertEquals(1L, response.getUserId());
        assertEquals(0, bd("500000").compareTo(response.getLoanAmount()));

        InOrder order = inOrder(userModuleApi, loanRepository);
        order.verify(userModuleApi).getUserProfile(1L);
        order.verify(loanRepository).save(any(LoanApplication.class));
    }

    @Test
    void createLoan_unknownUser_neverSaves() {
        when(userModuleApi.getUserProfile(99L)).thenThrow(new ApplicantNotFoundException("User not found with ID: 99"));

        assertThrows(ApplicantNotFoundException.class,
                () -> loanService.createLoan(new LoanRequestDTO(99L, bd("1000"), LoanType.HOME)));

        verify(loanRepository, never()).save(any());
    }

    @Test
    void getLoanById_notFound() {
        when(loanRepository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(LoanNotFoundException.class, () -> loanService.getLoanById(5L));
    }

    @Test
    void getLoansByUserId_checksUserExistsBeforeQuerying() {
        when(userModuleApi.getUserProfile(1L)).thenReturn(new UserProfile(1L, 25, bd("50000")));
        when(loanRepository.findByUserIdOrderByApplicationDateDesc(1L)).thenReturn(List.of(
                loan(1L, "1000", LoanType.PERSONAL),
                loan(1L, "2000", LoanType.HOME)));

        List<LoanResponseDTO> loans = loanService.getLoansByUserId(1L);

        assertEquals(2, loans.size());
        InOrder order = inOrder(userModuleApi, loanRepository);
        order.verify(userModuleApi).getUserProfile(1L);
        order.verify(loanRepository).findByUserIdOrderByApplicationDateDesc(1L);
    }

    @Test
    void evaluateLoan_approvesEligibleLoan() {
        LoanApplication loan = loan(1L, "500000", LoanType.PERSONAL);
        when(loanRepository.findById(10L)).thenReturn(Optional.of(loan));
        when(userModuleApi.getUserProfile(1L)).thenReturn(new UserProfile(1L, 25, bd("50000")));

        LoanEvaluationResponseDTO result = loanService.evaluateLoan(10L);

        assertTrue(result.approved());
        assertEquals(LoanStatus.APPROVED, result.status());
        assertEquals(LoanStatus.APPROVED, loan.getStatus());
        verify(loanRepository).save(loan);
    }

    @Test
    void evaluateLoan_rejectsLoanAboveEligibilityLimit() {
        LoanApplication loan = loan(2L, "500000", LoanType.HOME);   // limit is 20 x 20000 = 400000
        when(loanRepository.findById(11L)).thenReturn(Optional.of(loan));
        when(userModuleApi.getUserProfile(2L)).thenReturn(new UserProfile(2L, 30, bd("20000")));

        LoanEvaluationResponseDTO result = loanService.evaluateLoan(11L);

        assertFalse(result.approved());
        assertEquals(LoanStatus.REJECTED, result.status());
        assertEquals("Requested loan exceeds the eligibility limit.", result.reason());
        verify(loanRepository).save(loan);
    }

    @Test
    void evaluateLoan_alreadyEvaluated_doesNotCallUserServiceOrSave() {
        LoanApplication loan = loan(1L, "1000", LoanType.EDUCATION);
        loan.setStatus(LoanStatus.APPROVED);
        when(loanRepository.findById(12L)).thenReturn(Optional.of(loan));

        assertThrows(LoanAlreadyEvaluatedException.class, () -> loanService.evaluateLoan(12L));

        verify(userModuleApi, never()).getUserProfile(any());
        verify(loanRepository, never()).save(any());
    }

    @Test
    void evaluateLoan_notFound() {
        when(loanRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(LoanNotFoundException.class, () -> loanService.evaluateLoan(404L));
    }
}
