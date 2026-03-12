package com.library.exception;

public class LoanAlreadyReturnedException extends RuntimeException {
    public LoanAlreadyReturnedException(Long id) {
        super("Loan with id: " + id + " has already been returned");
    }
}