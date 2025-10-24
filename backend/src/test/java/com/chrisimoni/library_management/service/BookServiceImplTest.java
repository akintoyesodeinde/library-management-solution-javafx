package com.chrisimoni.library_management.service;

import com.chrisimoni.library_management.dto.BookRequestDto;
import com.chrisimoni.library_management.dto.BookResponseDto;
import com.chrisimoni.library_management.dto.PageResponse;
import com.chrisimoni.library_management.entity.Book;
import com.chrisimoni.library_management.exception.DuplicateResourceException;
import com.chrisimoni.library_management.exception.ResourceNotFoundException;
import com.chrisimoni.library_management.mapper.BookMapper;
import com.chrisimoni.library_management.repository.BookRepository;
import com.chrisimoni.library_management.repository.BookSpecification;
import com.chrisimoni.library_management.service.impl.BookServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static com.chrisimoni.library_management.common.MockData.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BookServiceImplTest {
    @InjectMocks
    private BookServiceImpl bookService;

    @Mock
    private BookRepository repository;


    @Test
    void addBook_shouldSaveAndReturnBook() {
        BookRequestDto request = mockCreateBookRequest();
        Book bookEntity = mockBook();
        Book savedBook = mockBook();

        when(repository.existsByIsbn(request.isbn())).thenReturn(false);
        try (MockedStatic<BookMapper> mapper = mockStatic(BookMapper.class)) {
            mapper.when(() -> BookMapper.toEntity(request)).thenReturn(bookEntity);
            mapper.when(() -> BookMapper.toDto(savedBook)).thenReturn(mockBookResponse(savedBook));

            when(repository.save(bookEntity)).thenReturn(savedBook);

            BookResponseDto response = bookService.addBook(request);

            assertNotNull(response);
            assertEquals(1L, response.id());
            assertEquals(request.title(), response.title());
            verify(repository).save(bookEntity);
        }
    }

    @Test
    void addBook_duplicateIsbn_shouldThrow() {
        BookRequestDto request = mockCreateBookRequest();
        when(repository.existsByIsbn(request.isbn())).thenReturn(true);

        DuplicateResourceException ex = assertThrows(DuplicateResourceException.class,
                () -> bookService.addBook(request));
        assertEquals("A book with this ISBN already exists", ex.getMessage());
        verify(repository, never()).save(any());
    }

    @Test
    void getAllBooks_shouldReturnPageResponse() {
        Pageable pageable = PageRequest.of(0, 10);
        Book book = mockBook();
        Page<Book> bookPage = new PageImpl<>(List.of(book), pageable, 1);

        when(repository.findAll(any(BookSpecification.class), eq(pageable))).thenReturn(bookPage);

        try (MockedStatic<BookMapper> mapper = mockStatic(BookMapper.class)) {
            mapper.when(() -> BookMapper.toDto(book)).thenReturn(mockBookResponse(book));
            mapper.when(() -> BookMapper.toPageResponse(any(Page.class))).thenCallRealMethod(); // Use real mapping if possible

            PageResponse response = bookService.getAllBooks("Title", pageable);

            assertNotNull(response);
            assertEquals(1, response.totalElements());
            assertEquals("Title", ((BookResponseDto) response.content().get(0)).title());
        }
    }

    @Test
    void getBookById_shouldReturnBook() {
        Book book = mockBook();
        when(repository.findById(1L)).thenReturn(Optional.of(book));

        try (MockedStatic<BookMapper> mapper = mockStatic(BookMapper.class)) {
            mapper.when(() -> BookMapper.toDto(book)).thenReturn(mockBookResponse(book));

            BookResponseDto response = bookService.getBookById(1L);

            assertEquals(1L, response.id());
            assertEquals("Title", response.title());
        }
    }

    @Test
    void getBookById_notFound_shouldThrow() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> bookService.getBookById(1L));
        assertTrue(ex.getMessage().contains("Book not found with id"));
    }

    @Test
    void updateBook_shouldUpdateAndReturn() {
        Book existing = mockBook();
        BookRequestDto request = mockUpdateBookRequest();
        Book updatedBook = mockBook();
        updatedBook.setTitle(request.title());
        updatedBook.setAuthor(request.author());
        updatedBook.setIsbn(request.isbn());

        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.existsByIsbnAndIdNot(request.isbn(), 1L)).thenReturn(false);

        try (MockedStatic<BookMapper> mapper = mockStatic(BookMapper.class)) {
            mapper.when(() -> BookMapper.toUpdateEntity(existing, request)).then(invocation -> null);
            mapper.when(() -> BookMapper.toDto(updatedBook)).thenReturn(mockBookResponse(updatedBook));
            when(repository.save(existing)).thenReturn(updatedBook);

            BookResponseDto response = bookService.updateBook(1L, request);

            assertEquals(request.title(), response.title());
            assertEquals(request.author(), response.author());
            assertEquals(request.isbn(), response.isbn());
        }
    }

    @Test
    void updateBook_duplicateIsbn_shouldThrow() {
        Book existing = mockBook();
        BookRequestDto request = mockUpdateBookRequest();

        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.existsByIsbnAndIdNot(request.isbn(), 1L)).thenReturn(true);

        DuplicateResourceException ex = assertThrows(DuplicateResourceException.class,
                () -> bookService.updateBook(1L, request));
        assertEquals("A book with this ISBN already exists", ex.getMessage());
    }

    @Test
    void deleteBook_shouldCallRepository() {
        Book existing = mockBook();
        when(repository.findById(1L)).thenReturn(Optional.of(existing));

        bookService.deleteBook(1L);

        verify(repository).delete(existing);
    }

    @Test
    void deleteBook_notFound_shouldThrow() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> bookService.deleteBook(1L));
    }

    private BookResponseDto mockBookResponse(Book book) {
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
}
