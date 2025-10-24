package com.chrisimoni.library_management.dto;

import lombok.Builder;

import java.util.List;

@Builder
public record PageResponse(
        List<BookResponseDto> content,
        int pageNumber,
        int pageSize,
        long totalElements,
        int totalPages,
        boolean isLast
) {}
