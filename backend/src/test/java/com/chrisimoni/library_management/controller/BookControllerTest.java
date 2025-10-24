package com.chrisimoni.library_management.controller;

import com.chrisimoni.library_management.dto.BookRequestDto;
import com.chrisimoni.library_management.entity.Book;
import com.chrisimoni.library_management.repository.BookRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static com.chrisimoni.library_management.common.MockData.mockCreateBookRequest;
import static com.chrisimoni.library_management.common.MockData.mockUpdateBookRequest;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class BookControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private BookRepository bookRepository;

    private Book savedBook;

    @BeforeEach
    void setUp() {
        bookRepository.deleteAll();

        // Prepare a sample book in DB
        savedBook = bookRepository.save(Book.builder()
                .title("Test Book")
                .author("John Doe")
                .isbn("ISBN12345")
                .publishedDate(LocalDate.now())
                .build());
    }

    @Test
    void testAddBook() throws Exception {
        BookRequestDto request = mockCreateBookRequest();

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Book added successfully"))
                .andExpect(jsonPath("$.data.title").value("Title"))
                .andExpect(jsonPath("$.data.author").value("Author"))
                .andExpect(jsonPath("$.data.isbn").value("ISBN123"));
    }

    @Test
    void testGetAllBooks() throws Exception {
        mockMvc.perform(get("/api/books")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(1)))
                .andExpect(jsonPath("$.data.content[0].title").value(savedBook.getTitle()));
    }

    @Test
    void testGetBookById() throws Exception {
        mockMvc.perform(get("/api/books/{id}", savedBook.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.title").value(savedBook.getTitle()))
                .andExpect(jsonPath("$.data.isbn").value(savedBook.getIsbn()));
    }

    @Test
    void testUpdateBook() throws Exception {
        BookRequestDto updateRequest = mockUpdateBookRequest();

        mockMvc.perform(put("/api/books/{id}", savedBook.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.title").value("Updated Title"))
                .andExpect(jsonPath("$.data.author").value("New Author"))
                .andExpect(jsonPath("$.data.isbn").value("ISBN456"));
    }

    @Test
    void testDeleteBook() throws Exception {
        mockMvc.perform(delete("/api/books/{id}", savedBook.getId()))
                .andExpect(status().isNoContent());

        // Verify book no longer exists
        mockMvc.perform(get("/api/books/{id}", savedBook.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void testFilterBooksByTitle() throws Exception {
        mockMvc.perform(get("/api/books")
                        .param("title", "Test Book"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].title").value("Test Book"));
    }

    @Test
    void testFilterBooksByAuthor() throws Exception {
        mockMvc.perform(get("/api/books")
                        .param("author", "John Doe"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].author").value("John Doe"));
    }

    @Test
    void testFilterBooksByIsbn() throws Exception {
        mockMvc.perform(get("/api/books")
                        .param("isbn", "ISBN12345"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].isbn").value("ISBN12345"));
    }
}
