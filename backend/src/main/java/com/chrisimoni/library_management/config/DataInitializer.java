package com.chrisimoni.library_management.config;

import com.chrisimoni.library_management.entity.Book;
import com.chrisimoni.library_management.repository.BookRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner loadSampleBooks(BookRepository repository) {
        return args -> {
            if (repository.count() > 0) return; // avoid duplicates

            Book book1 = new Book();
            book1.setTitle("Clean Code");
            book1.setAuthor("Robert C. Martin");
            book1.setIsbn("9780132350884");
            book1.setPublishedDate(LocalDate.now());

            Book book2 = new Book();
            book2.setTitle("Effective Java");
            book2.setAuthor("Joshua Bloch");
            book2.setIsbn("9780134685991");
            book2.setPublishedDate(LocalDate.now());

            Book book3 = new Book();
            book3.setTitle("Spring in Action");
            book3.setAuthor("Craig Walls");
            book3.setIsbn("9781617294945");
            book3.setPublishedDate(LocalDate.now());

            Book book4 = new Book();
            book4.setTitle("The Hobbit");
            book4.setAuthor("J.R.R. Tolkien");
            book4.setIsbn("9780547928227");
            book4.setPublishedDate(LocalDate.now());

            Book book5 = new Book();
            book5.setTitle("To Kill a Mockingbird");
            book5.setAuthor("Harper Lee");
            book5.setIsbn("9780061120084");
            book5.setPublishedDate(LocalDate.now());

            Book book6 = new Book();
            book6.setTitle("Sapiens: A Brief History of Humankind");
            book6.setAuthor("Yuval Noah Harari");
            book6.setIsbn("9780062316097");
            book6.setPublishedDate(LocalDate.now());

            Book book7 = new Book();
            book7.setTitle("1984");
            book7.setAuthor("George Orwell");
            book7.setIsbn("9780451524935");
            book7.setPublishedDate(LocalDate.now());

            repository.saveAll(java.util.List.of(
                    book1, book2, book3, book4, book5, book6, book7
            ));
        };
    }
}
