package com.library.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.library.dto.BookRequest;
import com.library.dto.BookResponse;
import com.library.entity.BookStatus;
import com.library.exception.BookNotFoundException;
import com.library.exception.GlobalExceptionHandler;
import com.library.service.LibraryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookController.class)
@Import(GlobalExceptionHandler.class)
class BookControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockitoBean  private LibraryService libraryService;

    private BookRequest bookRequest;
    private BookResponse bookResponse;

    @BeforeEach
    void setUp() {
        bookRequest = new BookRequest(
                "Clean Code", "Robert C. Martin", "9780132350884", 2008
        );
        bookResponse = new BookResponse(
                1L, "Clean Code", "Robert C. Martin",
                "9780132350884", 2008, BookStatus.AVAILABLE, LocalDateTime.now()
        );
    }

    @Test
    @DisplayName("POST /api/books con datos válidos retorna 201 Created")
    void createBook_validRequest_returns201() throws Exception {
        when(libraryService.registerBook(any(BookRequest.class))).thenReturn(bookResponse);

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bookRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Clean Code"))
                .andExpect(jsonPath("$.status").value("AVAILABLE"));
    }

    @Test
    @DisplayName("POST /api/books con ISBN inválido retorna 400 Bad Request")
    void createBook_invalidIsbn_returns400() throws Exception {
        BookRequest invalid = new BookRequest("Clean Code", "Author", "123", 2008);

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.isbn").exists());
    }

    @Test
    @DisplayName("GET /api/books/{id} con ID inexistente retorna 404 Not Found")
    void getBookById_notFound_returns404() throws Exception {
        when(libraryService.getBookById(99L)).thenThrow(new BookNotFoundException(99L));

        mockMvc.perform(get("/api/books/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Book not found with id: 99"));
    }
}