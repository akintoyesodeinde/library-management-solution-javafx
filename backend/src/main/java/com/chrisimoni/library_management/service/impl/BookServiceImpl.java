package com.chrisimoni.library_management.service.impl;

import com.chrisimoni.library_management.dto.BookRequestDto;
import com.chrisimoni.library_management.dto.BookResponseDto;
import com.chrisimoni.library_management.dto.PageResponse;
import com.chrisimoni.library_management.entity.Book;
import com.chrisimoni.library_management.exception.DuplicateResourceException;
import com.chrisimoni.library_management.exception.ResourceNotFoundException;
import com.chrisimoni.library_management.mapper.BookMapper;
import com.chrisimoni.library_management.repository.BookRepository;
import com.chrisimoni.library_management.repository.BookSpecification;
import com.chrisimoni.library_management.service.BookService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class BookServiceImpl implements BookService {
    private final BookRepository repository;

    @Override
    @Transactional
    public BookResponseDto addBook(BookRequestDto request) {
        if (repository.existsByIsbn(request.isbn())) {
            throw new DuplicateResourceException("A book with this ISBN already exists");
        }

        Book book = BookMapper.toEntity(request);
        Book createdBook = repository.save(book);

        return BookMapper.toDto(createdBook);
    }

    @Override
    public PageResponse getAllBooks(String searchText, Pageable pageable) {
        BookSpecification spec = new BookSpecification(searchText);

        Page<Book> books = repository.findAll(spec, pageable);
        return BookMapper.toPageResponse(books.map(BookMapper::toDto));
    }

    @Override
    public BookResponseDto getBookById(Long id) {
        return BookMapper.toDto(findBook(id));
    }

    @Override
    @Transactional
    public BookResponseDto updateBook(Long id, BookRequestDto request) {
        Book book = findBook(id);

        if (request.isbn() != null) {
            if (repository.existsByIsbnAndIdNot(request.isbn(), id)) {
                throw new DuplicateResourceException("A book with this ISBN already exists");
            }
            book.setIsbn(request.isbn());
        }

        BookMapper.toUpdateEntity(book, request);

        Book updatedBook = repository.save(book);
        return BookMapper.toDto(updatedBook);
    }

    @Override
    @Transactional
    public void deleteBook(Long id) {
        repository.delete(findBook(id));
    }

    private Book findBook(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));
    }
}
