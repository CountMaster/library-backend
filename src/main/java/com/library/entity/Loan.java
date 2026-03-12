package com.library.entity;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "loans")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Loan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;
 
    @Column(nullable = false)
    private String borrowerName;
 
    @Column(nullable = false)
    private String borrowerEmail; 
    
    private LocalDate loanDate;

    private LocalDate dueDate;

    private LocalDate returnDate;

    public boolean isOverdue() {
        return dueDate != null 
            && returnDate == null 
            && dueDate.isBefore(LocalDate.now());
    }
}