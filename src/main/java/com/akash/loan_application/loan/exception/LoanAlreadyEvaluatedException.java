package com.akash.loan_application.loan.exception;

public class LoanAlreadyEvaluatedException extends RuntimeException {

    public LoanAlreadyEvaluatedException(String message) {
        super(message);
    }
}
