package com.chrisimoni.library_management.controller;

import com.chrisimoni.library_management.dto.ApiResponse;
import com.chrisimoni.library_management.dto.BookRequestDto;
import com.chrisimoni.library_management.dto.BookResponseDto;
import com.chrisimoni.library_management.dto.PageResponse;
import com.chrisimoni.library_management.service.BookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {
    private final BookService bookService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<BookResponseDto> addBook(@Valid @RequestBody BookRequestDto request) {
        BookResponseDto response = bookService.addBook(request);
        return ApiResponse.success("Book added successfully", response);
    }

    @GetMapping
    public ApiResponse<PageResponse> getAllBooks(
            @RequestParam(required = false) String searchText,
            @PageableDefault(size = 100, sort = "id") Pageable pageable
    ) {
        PageResponse response = bookService.getAllBooks(searchText, pageable);
        return ApiResponse.success("Books retrieved successfully", response);
    }

    @GetMapping("/{id}")
    public ApiResponse<BookResponseDto> getBookById(@PathVariable Long id) {
        BookResponseDto response = bookService.getBookById(id);
        return ApiResponse.success("Book retrieved successfully", response);
    }

    @PutMapping("/{id}")
    public ApiResponse<BookResponseDto> updateBook(
            @PathVariable Long id,
            @Valid @RequestBody BookRequestDto request) {
        BookResponseDto response = bookService.updateBook(id, request);
        return ApiResponse.success("Book updated successfully", response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        bookService.deleteBook(id);
        return ResponseEntity.noContent().build();
    }
}
