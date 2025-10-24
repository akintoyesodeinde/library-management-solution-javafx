package com.chrisimoni.library_management.service;

import com.chrisimoni.library_management.dto.BookRequestDto;
import com.chrisimoni.library_management.dto.BookResponseDto;
import com.chrisimoni.library_management.dto.PageResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;

public interface BookService {
    BookResponseDto addBook(BookRequestDto request);
    PageResponse getAllBooks(String searchText, Pageable pageable);
    BookResponseDto getBookById(Long id);
    BookResponseDto updateBook(Long id, @Valid BookRequestDto request);
    void deleteBook(Long id);
}
