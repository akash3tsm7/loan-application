package com.akash.loan_application.controller;

import com.akash.loan_application.dto.LoanEvaluationResponseDTO;
import com.akash.loan_application.dto.LoanRequestDTO;
import com.akash.loan_application.dto.LoanResponseDTO;
import com.akash.loan_application.entity.LoanStatus;
import com.akash.loan_application.entity.LoanType;
import com.akash.loan_application.exception.ApplicantNotFoundException;
import com.akash.loan_application.exception.LoanAlreadyEvaluatedException;
import com.akash.loan_application.exception.LoanNotFoundException;
import com.akash.loan_application.exception.UserServiceUnavailableException;
import com.akash.loan_application.service.LoanService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Web slice: controller + validation + GlobalExceptionHandler; the service is mocked. */
@WebMvcTest(LoanController.class)
class LoanControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LoanService loanService;

    private static final String VALID_BODY = "{\"userId\":1,\"loanAmount\":500000,\"loanType\":\"PERSONAL\"}";

    private LoanResponseDTO sampleLoan() {
        return new LoanResponseDTO(1L, 1L, new BigDecimal("500000"), LoanType.PERSONAL,
                LoanStatus.PENDING, LocalDateTime.now());
    }

    @Test
    void createLoan_returns201() throws Exception {
        when(loanService.createLoan(any(LoanRequestDTO.class))).thenReturn(sampleLoan());

        mockMvc.perform(post("/api/loans").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.loanType").value("PERSONAL"));
    }

    @Test
    void createLoan_zeroAmount_returns400() throws Exception {
        mockMvc.perform(post("/api/loans").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":1,\"loanAmount\":0,\"loanType\":\"PERSONAL\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verifyNoInteractions(loanService);
    }

    @Test
    void createLoan_missingFields_returns400() throws Exception {
        mockMvc.perform(post("/api/loans").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(loanService);
    }

    @Test
    void createLoan_tooManyDecimals_returns400() throws Exception {
        mockMvc.perform(post("/api/loans").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":1,\"loanAmount\":100.555,\"loanType\":\"HOME\"}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(loanService);
    }

    @Test
    void createLoan_invalidEnum_returns400() throws Exception {
        mockMvc.perform(post("/api/loans").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":1,\"loanAmount\":1000,\"loanType\":\"CAR\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verifyNoInteractions(loanService);
    }

    @Test
    void createLoan_malformedJson_returns400() throws Exception {
        mockMvc.perform(post("/api/loans").contentType(MediaType.APPLICATION_JSON).content("{not json"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createLoan_unknownUser_returns404() throws Exception {
        when(loanService.createLoan(any(LoanRequestDTO.class)))
                .thenThrow(new ApplicantNotFoundException("User not found with ID: 1"));

        mockMvc.perform(post("/api/loans").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void createLoan_userServiceDown_returns503() throws Exception {
        when(loanService.createLoan(any(LoanRequestDTO.class)))
                .thenThrow(new UserServiceUnavailableException("User Service is currently unavailable.", null));

        mockMvc.perform(post("/api/loans").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value(503));
    }

    @Test
    void getLoan_notFound_returns404() throws Exception {
        when(loanService.getLoanById(5L)).thenThrow(new LoanNotFoundException("Loan application not found: 5"));

        mockMvc.perform(get("/api/loans/5")).andExpect(status().isNotFound());
    }

    @Test
    void getLoan_nonNumericId_returns400() throws Exception {
        mockMvc.perform(get("/api/loans/abc")).andExpect(status().isBadRequest());

        verifyNoInteractions(loanService);
    }

    @Test
    void getLoansByUser_returnsList() throws Exception {
        when(loanService.getLoansByUserId(1L)).thenReturn(List.of(sampleLoan()));

        mockMvc.perform(get("/api/loans/user/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].userId").value(1));
    }

    @Test
    void evaluate_returns200WithDecision() throws Exception {
        when(loanService.evaluateLoan(3L))
                .thenReturn(new LoanEvaluationResponseDTO(3L, LoanStatus.APPROVED, true, "ok"));

        mockMvc.perform(post("/api/loans/3/evaluate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.loanId").value(3))
                .andExpect(jsonPath("$.status").value("APPROVED"))
                .andExpect(jsonPath("$.approved").value(true));
    }

    @Test
    void evaluate_alreadyEvaluated_returns409() throws Exception {
        when(loanService.evaluateLoan(3L))
                .thenThrow(new LoanAlreadyEvaluatedException("This loan application has already been evaluated."));

        mockMvc.perform(post("/api/loans/3/evaluate"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }
}
