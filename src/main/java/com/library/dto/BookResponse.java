package com.library.dto;

import com.library.entity.BookStatus;
import java.time.LocalDateTime;

public record BookResponse(
    Long id,
    String title,
    String author,
    String isbn,
    Integer publicationYear,
    BookStatus status,
    LocalDateTime createdAt
) {}