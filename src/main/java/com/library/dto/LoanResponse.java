package com.library.dto;

import java.time.LocalDate;

public record LoanResponse(
    Long id,
    Long bookId,
    String bookTitle,
    String bookIsbn,
    String borrowerName,
    String borrowerEmail,
    LocalDate loanDate,
    LocalDate dueDate,
    LocalDate returnDate,
    boolean overdue
) {}