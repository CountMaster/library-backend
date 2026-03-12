package com.library.controller;

import com.library.dto.LoanResponse;
import com.library.service.LibraryService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/loans")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class LoanController {

    private final LibraryService libraryService;
 
    public record LoanRequest(
        @NotNull(message = "Book ID is required")
        Long bookId,

        @NotBlank(message = "Borrower name is required")
        String borrowerName,

        @NotBlank(message = "Borrower email is required")
        @Email(message = "Must be a valid email")
        String borrowerEmail
    ) {}

    @PostMapping
    public ResponseEntity<LoanResponse> borrowBook(@Valid @RequestBody LoanRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(libraryService.borrowBook(
                        request.bookId(),
                        request.borrowerName(),
                        request.borrowerEmail()
                ));
    }

    @PutMapping("/{id}/return")
    public ResponseEntity<LoanResponse> returnBook(@PathVariable Long id) {
        return ResponseEntity.ok(libraryService.returnBook(id));
    }

    @GetMapping("/active")
    public ResponseEntity<List<LoanResponse>> getActiveLoans() {
        return ResponseEntity.ok(libraryService.getActiveLoans());
    }

    @GetMapping("/overdue")
    public ResponseEntity<List<LoanResponse>> getOverdueLoans() {
        return ResponseEntity.ok(libraryService.getOverdueLoans());
    }
}