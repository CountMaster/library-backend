package com.library.repository;

import com.library.entity.Loan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface LoanRepository extends JpaRepository<Loan, Long> {

    List<Loan> findByBorrowerEmail(String email);

    List<Loan> findByReturnDateIsNull();

    @Query("SELECT l FROM Loan l WHERE " +
            "l.dueDate < CURRENT_DATE AND " +
            "l.returnDate IS NULL")
    List<Loan> findOverdueLoans();

    boolean existsByBookIdAndReturnDateIsNull(Long bookId);

    // Buscar todos los préstamos de un libro (incluyendo históricos)
    List<Loan> findByBookId(Long bookId);
}