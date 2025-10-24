package com.chrisimoni.library_management.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record BookResponseDto(
        Long id,
        String title,
        String author,
        String isbn,
        LocalDate publishedDate,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
