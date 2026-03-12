package com.library.mapper;

import com.library.dto.BookRequest;
import com.library.dto.BookResponse;
import com.library.entity.Book;
import com.library.entity.BookStatus;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

@Component
public class BookMapper {

    public Book toEntity(BookRequest dto) {
        return Book.builder()
                .title(dto.title())
                .author(dto.author())
                .isbn(dto.isbn())
                .publicationYear(dto.publicationYear())
                .status(BookStatus.AVAILABLE)
                .createdAt(LocalDateTime.now())
                .build();
    }

    public BookResponse toDTO(Book book) {
        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getIsbn(),
                book.getPublicationYear(),
                book.getStatus(),
                book.getCreatedAt()
        );
    }
}