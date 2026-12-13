package com.akash.loan_application.controller;

import com.akash.loan_application.dto.LoanEvaluationResponseDTO;
import com.akash.loan_application.dto.LoanRequestDTO;
import com.akash.loan_application.dto.LoanResponseDTO;
import com.akash.loan_application.exception.ErrorResponse;
import com.akash.loan_application.service.LoanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/loans")
@Tag(name = "Loans", description = "Apply for loans and evaluate them")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @Operation(summary = "Apply for a loan",
            description = "Checks that the user exists in user-service, then stores the loan as PENDING.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Loan created with status PENDING"),
            @ApiResponse(responseCode = "400", description = "Validation failed, bad loan type or malformed body",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "User not found in user-service",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "503", description = "user-service is unavailable",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<LoanResponseDTO> createLoan(@Valid @RequestBody LoanRequestDTO requestDTO) {

        LoanResponseDTO response = loanService.createLoan(requestDTO);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Get a loan by id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Loan found"),
            @ApiResponse(responseCode = "404", description = "Loan not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<LoanResponseDTO> getLoanById(@PathVariable Long id) {

        return ResponseEntity.ok(loanService.getLoanById(id));
    }

    @Operation(summary = "List all loans of a user, newest first")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Loans returned (may be empty)"),
            @ApiResponse(responseCode = "404", description = "User not found in user-service",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "503", description = "user-service is unavailable",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<LoanResponseDTO>> getLoansByUserId(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                loanService.getLoansByUserId(userId)
        );
    }

    @Operation(summary = "Evaluate a pending loan",
            description = "Applies the approval rules and sets the status to APPROVED or REJECTED.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Decision made"),
            @ApiResponse(responseCode = "404", description = "Loan or user not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Loan already evaluated",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "503", description = "user-service is unavailable",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping("/{id}/evaluate")
    public ResponseEntity<LoanEvaluationResponseDTO> evaluateLoan(@PathVariable Long id) {

        return ResponseEntity.ok(loanService.evaluateLoan(id));
    }
}
