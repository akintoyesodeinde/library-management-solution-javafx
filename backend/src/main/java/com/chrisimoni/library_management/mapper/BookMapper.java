package com.chrisimoni.library_management.mapper;

import com.chrisimoni.library_management.dto.BookRequestDto;
import com.chrisimoni.library_management.dto.BookResponseDto;
import com.chrisimoni.library_management.dto.PageResponse;
import com.chrisimoni.library_management.entity.Book;
import org.springframework.data.domain.Page;

public class BookMapper {
    public static Book toEntity(BookRequestDto dto) {
        if (dto == null) return null;

        Book book = new Book();
        book.setTitle(dto.title());
        book.setAuthor(dto.author());
        book.setIsbn(dto.isbn());
        book.setPublishedDate(dto.publishedDate());
        return book;
    }

    public static BookResponseDto toDto(Book book) {
        if (book == null) return null;

        return new BookResponseDto(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getIsbn(),
                book.getPublishedDate(),
                book.getCreatedAt(),
                book.getUpdatedAt()
        );
    }

    public static void toUpdateEntity(Book book, BookRequestDto dto) {
        if (dto.title() != null) {
            book.setTitle(dto.title());
        }
        if (dto.author() != null) {
            book.setAuthor(dto.author());
        }
        if (dto.isbn() != null) {
            book.setIsbn(dto.isbn());
        }
        if(dto.publishedDate() != null) {
            book.setPublishedDate(dto.publishedDate());
        }
    }

    public static PageResponse toPageResponse(Page<BookResponseDto> page) {
        return PageResponse.builder()
                .content(page.getContent())
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .isLast(page.isLast())
                .build();
    }
}
