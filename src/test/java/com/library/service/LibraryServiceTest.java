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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LibraryServiceTest {

    @Mock private BookRepository bookRepository;
    @Mock private LoanRepository loanRepository;
    @Mock private BookMapper bookMapper;
    @Mock private LoanMapper loanMapper;

    @InjectMocks
    private LibraryService libraryService;

    private BookRequest bookRequest;
    private Book book;
    private BookResponse bookResponse;
    private Loan loan;
    private LoanResponse loanResponse;

    @BeforeEach
    void setUp() {
        bookRequest = new BookRequest(
                "Clean Code",
                "Robert C. Martin",
                "9780132350884",
                2008
        );

        book = Book.builder()
                .id(1L)
                .title("Clean Code")
                .author("Robert C. Martin")
                .isbn("9780132350884")
                .publicationYear(2008)
                .status(BookStatus.AVAILABLE)
                .createdAt(LocalDateTime.now())
                .build();

        bookResponse = new BookResponse(
                1L, "Clean Code", "Robert C. Martin",
                "9780132350884", 2008, BookStatus.AVAILABLE,
                LocalDateTime.now()
        );

        loan = Loan.builder()
                .id(1L)
                .book(book)
                .borrowerName("John Doe")
                .borrowerEmail("john@example.com")
                .loanDate(LocalDate.now())
                .dueDate(LocalDate.now().plusDays(14))
                .build();

        loanResponse = new LoanResponse(
                1L, 1L, "Clean Code", "9780132350884",
                "John Doe", "john@example.com",
                LocalDate.now(), LocalDate.now().plusDays(14),
                null, false
        );
    }

    // ── Book Tests ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("Registrar libro con ISBN duplicado debe lanzar DuplicateIsbnException")
    void registerBook_duplicateIsbn_throwsException() {
        when(bookRepository.findByIsbn("9780132350884"))
                .thenReturn(Optional.of(book));

        assertThrows(DuplicateIsbnException.class, () ->
                libraryService.registerBook(bookRequest));

        verify(bookRepository, never()).save(any());
    }

    @Test
    @DisplayName("Registrar libro válido debe guardarlo y retornar response")
    void registerBook_validBook_success() {
        when(bookRepository.findByIsbn("9780132350884")).thenReturn(Optional.empty());
        when(bookMapper.toEntity(bookRequest)).thenReturn(book);
        when(bookRepository.save(book)).thenReturn(book);
        when(bookMapper.toDTO(book)).thenReturn(bookResponse);

        BookResponse result = libraryService.registerBook(bookRequest);

        assertNotNull(result);
        assertEquals("Clean Code", result.title());
        assertEquals(BookStatus.AVAILABLE, result.status());
        verify(bookRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("Obtener libro por ID inexistente debe lanzar BookNotFoundException")
    void getBookById_notFound_throwsException() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(BookNotFoundException.class, () ->
                libraryService.getBookById(99L));
    }

    @Test
    @DisplayName("Eliminar libro con estado BORROWED debe lanzar BookNotAvailableException")
    void deleteBook_borrowedBook_throwsException() {
        book.setStatus(BookStatus.BORROWED);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        assertThrows(BookNotAvailableException.class, () ->
                libraryService.deleteBook(1L));

        verify(bookRepository, never()).delete(any());
    }

    @Test
    @DisplayName("Buscar libros con keyword null debe retornar todos los libros")
    void searchBooks_nullKeyword_returnsAll() {
        when(bookRepository.findAll()).thenReturn(List.of(book));
        when(bookMapper.toDTO(book)).thenReturn(bookResponse);

        var result = libraryService.searchBooks(null);

        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        verify(bookRepository, times(1)).findAll();
        verify(bookRepository, never()).searchByTitleOrAuthor(any());
    }
 

    @Test
    @DisplayName("Prestar libro disponible debe funcionar correctamente")
    void borrowBook_availableBook_success() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(loanRepository.save(any(Loan.class))).thenReturn(loan);
        when(loanMapper.toDTO(loan)).thenReturn(loanResponse);

        LoanResponse result = libraryService.borrowBook(1L, "John Doe", "john@example.com");

        assertNotNull(result);
        assertEquals("John Doe", result.borrowerName());
        assertEquals(BookStatus.BORROWED, book.getStatus());
        verify(bookRepository, times(1)).save(book);
        verify(loanRepository, times(1)).save(any(Loan.class));
    }

    @Test
    @DisplayName("Prestar libro no disponible debe lanzar BookNotAvailableException")
    void borrowBook_unavailableBook_throwsException() {
        book.setStatus(BookStatus.BORROWED);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        assertThrows(BookNotAvailableException.class, () ->
                libraryService.borrowBook(1L, "John Doe", "john@example.com"));

        verify(loanRepository, never()).save(any());
    }

    @Test
    @DisplayName("Prestar libro inexistente debe lanzar BookNotFoundException")
    void borrowBook_bookNotFound_throwsException() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(BookNotFoundException.class, () ->
                libraryService.borrowBook(99L, "John Doe", "john@example.com"));
    }

    @Test
    @DisplayName("Devolver libro prestado debe actualizar estado correctamente")
    void returnBook_borrowedBook_updatesStatus() {
        when(loanRepository.findById(1L)).thenReturn(Optional.of(loan));
        when(loanRepository.save(any(Loan.class))).thenReturn(loan);
        when(loanMapper.toDTO(loan)).thenReturn(loanResponse);

        LoanResponse result = libraryService.returnBook(1L);

        assertNotNull(result);
        assertNotNull(loan.getReturnDate());
        assertEquals(BookStatus.AVAILABLE, book.getStatus());
        verify(loanRepository, times(1)).save(loan);
    }

    @Test
    @DisplayName("Devolver préstamo ya devuelto debe lanzar LoanAlreadyReturnedException")
    void returnBook_alreadyReturned_throwsException() {
        loan.setReturnDate(LocalDate.now().minusDays(1));
        when(loanRepository.findById(1L)).thenReturn(Optional.of(loan));

        assertThrows(LoanAlreadyReturnedException.class, () ->
                libraryService.returnBook(1L));

        verify(loanRepository, never()).save(any());
    }
}