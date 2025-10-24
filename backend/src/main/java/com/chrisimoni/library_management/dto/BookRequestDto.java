package com.chrisimoni.library_management.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record BookRequestDto(
        @NotBlank(message = "Title is required")
        @Size(max = 255, message = "Title must not exceed 255 characters")
        String title,

        @NotBlank(message = "Author is required")
        @Size(max = 255, message = "Author name must not exceed 255 characters")
        String author,

        @NotBlank(message = "ISBN is required")
        String isbn,

        @NotNull(message = "Published date is required")
        @PastOrPresent(message = "Published date cannot be in the future")
        LocalDate publishedDate
) {
}
