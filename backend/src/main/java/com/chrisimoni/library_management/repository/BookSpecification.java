package com.chrisimoni.library_management.repository;

import com.chrisimoni.library_management.entity.Book;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;

public class BookSpecification implements Specification<Book> {
    private final String searchText;

    public BookSpecification(String searchText) {
        this.searchText = searchText;
    }

    @Override
    public Predicate toPredicate(Root<Book> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
        if (searchText == null || searchText.isBlank()) {
            return builder.conjunction(); // no filtering — return all books
        }

        String searchPattern = "%" + searchText.toLowerCase() + "%";

        Predicate titlePredicate = builder.like(builder.lower(root.get("title")), searchPattern);
        Predicate authorPredicate = builder.like(builder.lower(root.get("author")), searchPattern);
        Predicate isbnPredicate = builder.like(builder.lower(root.get("isbn")), searchPattern);

        // Combine with OR — match if any field contains the text
        return builder.or(titlePredicate, authorPredicate, isbnPredicate);
    }
}
