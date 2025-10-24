package com.chrisimoni.library_management.common;

import com.chrisimoni.library_management.dto.BookRequestDto;
import com.chrisimoni.library_management.entity.Book;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class MockData {
    public static Book mockBook() {
        LocalDateTime now = LocalDateTime.now();
        return Book.builder()
                .id(1L)
                .title("Title")
                .author("Author")
                .isbn("ISBN123")
                .publishedDate(LocalDate.now())
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    public static BookRequestDto mockCreateBookRequest() {
        return new BookRequestDto(
                "Title",
                "Author",
                "ISBN123",
                LocalDate.now());
    }

    public static BookRequestDto mockUpdateBookRequest() {
        return new BookRequestDto(
                "Updated Title",
                "New Author",
                "ISBN456",
                LocalDate.now());
    }
}
