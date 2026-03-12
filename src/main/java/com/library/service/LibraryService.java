package com.library.service;

import com.library.dto.BookRequest;
import com.library.dto.BookResponse;
import com.library.dto.LoanResponse;
import com.library.entity.Book;
import com.library.entity.BookStatus;
import com.library.entity.Loan;
import com.library.exception.*;
import com.library.mapper.BookMapper;
import com.library.mapper.LoanMapper;
import com.library.repository.BookRepository;
import com.library.repository.LoanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
@RequiredArgsConstructor
public class LibraryService {

    private final BookRepository bookRepository;
    private final LoanRepository loanRepository;
    private final BookMapper bookMapper;
    private final LoanMapper loanMapper;

    // ── Books ──────────────────────────────────────────────────────────────

    public BookResponse registerBook(BookRequest request) {
        bookRepository.findByIsbn(request.isbn())
                .ifPresent(b -> { throw new DuplicateIsbnException(request.isbn()); });

        Book book = bookMapper.toEntity(request);
        return bookMapper.toDTO(bookRepository.save(book));
    }

    @Transactional(readOnly = true)
    public List<BookResponse> getAllBooks() {
        return bookRepository.findAll()
                .stream()
                .map(bookMapper::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public BookResponse getBookById(Long id) {
        return bookMapper.toDTO(
                bookRepository.findById(id)
                        .orElseThrow(() -> new BookNotFoundException(id))
        );
    }

    @Transactional(readOnly = true)
    public List<BookResponse> searchBooks(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return getAllBooks();
        }
        return bookRepository.searchByTitleOrAuthor(keyword)
                .stream()
                .map(bookMapper::toDTO)
                .toList();
    }

    public void deleteBook(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException(id));

        if (book.getStatus() != BookStatus.AVAILABLE) {
            throw new BookNotAvailableException(book.getIsbn());
        }

        if (loanRepository.existsByBookIdAndReturnDateIsNull(id)) {
            throw new BookHasActiveLoansException(id);
        }

        List<Loan> loans = loanRepository.findByBookId(id);
        loanRepository.deleteAll(loans);
        bookRepository.delete(book);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getLibraryStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalBooks", bookRepository.count());
        stats.put("availableBooks", bookRepository.findByStatus(BookStatus.AVAILABLE).size());
        stats.put("borrowedBooks", bookRepository.findByStatus(BookStatus.BORROWED).size());
        stats.put("activeLoans", loanRepository.findByReturnDateIsNull().size());
        stats.put("overdueLoans", loanRepository.findOverdueLoans().size());
        return stats;
    }

    // ── Loans ──────────────────────────────────────────────────────────────

    public LoanResponse borrowBook(Long bookId, String borrowerName, String borrowerEmail) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new BookNotFoundException(bookId));

        if (book.getStatus() != BookStatus.AVAILABLE) {
            throw new BookNotAvailableException(book.getIsbn());
        }

        book.setStatus(BookStatus.BORROWED);
        bookRepository.save(book);

        Loan loan = Loan.builder()
                .book(book)
                .borrowerName(borrowerName)
                .borrowerEmail(borrowerEmail)
                .loanDate(LocalDate.now())
                .dueDate(LocalDate.now().plusDays(14))
                .build();

        return loanMapper.toDTO(loanRepository.save(loan));
    }

    public LoanResponse returnBook(Long loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new LoanNotFoundException(loanId));

        if (loan.getReturnDate() != null) {
            throw new LoanAlreadyReturnedException(loanId);
        }

        loan.setReturnDate(LocalDate.now());

        Book book = loan.getBook();
        book.setStatus(BookStatus.AVAILABLE);
        bookRepository.save(book);

        return loanMapper.toDTO(loanRepository.save(loan));
    }

    @Transactional(readOnly = true)
    public List<LoanResponse> getActiveLoans() {
        return loanRepository.findByReturnDateIsNull()
                .stream()
                .map(loanMapper::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<LoanResponse> getOverdueLoans() {
        return loanRepository.findOverdueLoans()
                .stream()
                .map(loanMapper::toDTO)
                .toList();
    }
}