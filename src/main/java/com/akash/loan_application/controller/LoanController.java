package com.akash.loan_application.controller;

import com.akash.loan_application.dto.LoanEvaluationResponseDTO;
import com.akash.loan_application.dto.LoanRequestDTO;
import com.akash.loan_application.dto.LoanResponseDTO;
import com.akash.loan_application.service.LoanService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @PostMapping
    public ResponseEntity<LoanResponseDTO> createLoan(@Valid @RequestBody LoanRequestDTO requestDTO) {

        LoanResponseDTO response = loanService.createLoan(requestDTO);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<LoanResponseDTO> getLoanById(@PathVariable Long id) {

        return ResponseEntity.ok(loanService.getLoanById(id));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<LoanResponseDTO>> getLoansByUserId(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                loanService.getLoansByUserId(userId)
        );
    }

    @PostMapping("/{id}/evaluate")
    public ResponseEntity<LoanEvaluationResponseDTO> evaluateLoan(@PathVariable Long id) {

        return ResponseEntity.ok(loanService.evaluateLoan(id));
    }
}
