package com.library.service;

import com.library.dto.BookRequest;
import com.library.dto.BookResponse;
import com.library.dto.LoanResponse;
import java.util.List;
import java.util.Map;

public interface LibraryService {
    // Libros
    BookResponse registerBook(BookRequest request);
    List<BookResponse> getAllBooks();
    BookResponse getBookById(Long id);
    List<BookResponse> searchBooks(String keyword);
    void deleteBook(Long id);
    Map<String, Object> getLibraryStats();

    // Préstamos
    LoanResponse borrowBook(Long bookId, String borrowerName, String borrowerEmail);
    LoanResponse returnBook(Long loanId);
    List<LoanResponse> getActiveLoans();
    List<LoanResponse> getOverdueLoans();
}