package com.library.controller;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;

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

import com.library.dto.LoanResponse;
import com.library.exception.BookNotAvailableException;
import com.library.exception.GlobalExceptionHandler;
import com.library.exception.LoanNotFoundException;
import com.library.service.LibraryService;

@WebMvcTest(LoanController.class)
@Import(GlobalExceptionHandler.class)
class LoanControllerTest {

        @Autowired
        private MockMvc mockMvc;
        
        @MockitoBean
        private LibraryService libraryService;

        private LoanResponse loanResponse;

        @BeforeEach
        void setUp() {
                loanResponse = new LoanResponse(
                                1L, 1L, "Clean Code", "9780132350884",
                                "John Doe", "john@example.com",
                                LocalDate.now(), LocalDate.now().plusDays(14),
                                null, false);
        }

        @Test
        @DisplayName("POST /api/loans con datos válidos retorna 201 Created")
        void borrowBook_validRequest_returns201() throws Exception {
                when(libraryService.borrowBook(anyLong(), anyString(), anyString()))
                                .thenReturn(loanResponse);

                mockMvc.perform(post("/api/loans")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                    {
                                                      "bookId": 1,
                                                      "borrowerName": "John Doe",
                                                      "borrowerEmail": "john@example.com"
                                                    }
                                                """))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.borrowerName").value("John Doe"))
                                .andExpect(jsonPath("$.overdue").value(false));
        }

        @Test
        @DisplayName("POST /api/loans con email inválido retorna 400 Bad Request")
        void borrowBook_invalidEmail_returns400() throws Exception {
                mockMvc.perform(post("/api/loans")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                    {
                                                      "bookId": 1,
                                                      "borrowerName": "John Doe",
                                                      "borrowerEmail": "not-valid-email"
                                                    }
                                                """))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.details.borrowerEmail").exists());
        }

        @Test
        @DisplayName("POST /api/loans con libro no disponible retorna 409 Conflict")
        void borrowBook_bookNotAvailable_returns409() throws Exception {
                when(libraryService.borrowBook(anyLong(), anyString(), anyString()))
                                .thenThrow(new BookNotAvailableException("9780132350884"));

                mockMvc.perform(post("/api/loans")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                    {
                                                      "bookId": 1,
                                                      "borrowerName": "John Doe",
                                                      "borrowerEmail": "john@example.com"
                                                    }
                                                """))
                                .andExpect(status().isConflict())
                                .andExpect(jsonPath("$.message")
                                                .value("Book with ISBN 9780132350884 is not available"));
        }

        @Test
        @DisplayName("PUT /api/loans/{id}/return con ID válido retorna 200 OK")
        void returnBook_validId_returns200() throws Exception {
                LoanResponse returned = new LoanResponse(
                                1L, 1L, "Clean Code", "9780132350884",
                                "John Doe", "john@example.com",
                                LocalDate.now(), LocalDate.now().plusDays(14),
                                LocalDate.now(), false);
                when(libraryService.returnBook(1L)).thenReturn(returned);

                mockMvc.perform(put("/api/loans/1/return"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.returnDate").exists());
        }

        @Test
        @DisplayName("PUT /api/loans/{id}/return con ID inexistente retorna 404")
        void returnBook_notFound_returns404() throws Exception {
                when(libraryService.returnBook(99L)).thenThrow(new LoanNotFoundException(99L));

                mockMvc.perform(put("/api/loans/99/return"))
                                .andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.message").value("Loan not found with id: 99"));
        }

        @Test
        @DisplayName("GET /api/loans/active retorna lista de préstamos activos")
        void getActiveLoans_returnsListWith200() throws Exception {
                when(libraryService.getActiveLoans()).thenReturn(List.of(loanResponse));

                mockMvc.perform(get("/api/loans/active"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$[0].borrowerName").value("John Doe"));
        }

        @Test
        @DisplayName("GET /api/loans/overdue retorna lista de préstamos vencidos")
        void getOverdueLoans_returnsListWith200() throws Exception {
                LoanResponse overdue = new LoanResponse(
                                2L, 1L, "Clean Code", "9780132350884",
                                "Jane Doe", "jane@example.com",
                                LocalDate.now().minusDays(20),
                                LocalDate.now().minusDays(6),
                                null, true);
                when(libraryService.getOverdueLoans()).thenReturn(List.of(overdue));

                mockMvc.perform(get("/api/loans/overdue"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$[0].overdue").value(true))
                                .andExpect(jsonPath("$[0].borrowerName").value("Jane Doe"));
        }
}