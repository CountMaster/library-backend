package com.library.exception;

public class BookHasActiveLoansException extends RuntimeException {
    public BookHasActiveLoansException(Long id) {
        super("Book with id: " + id + " has associated loans and cannot be deleted");
    }
}