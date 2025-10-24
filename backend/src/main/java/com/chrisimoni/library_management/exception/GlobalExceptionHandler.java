package com.chrisimoni.library_management.exception;

import com.chrisimoni.library_management.dto.ApiErrorDetail;
import com.chrisimoni.library_management.dto.ErrorApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.util.ArrayList;
import java.util.List;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorApiResponse handleMethodArgumentNotValid(MethodArgumentNotValidException ex, WebRequest request) {
        List<ApiErrorDetail> errors = new ArrayList<>(ex.getBindingResult().getFieldErrors().stream()
                .map(error -> ApiErrorDetail.builder()
                        .field(error.getField())
                        .message(error.getDefaultMessage())
                        .build())
                .toList());

        return ErrorApiResponse.create(
                HttpStatus.BAD_REQUEST.name(),
                "One or more validation errors occurred.",
                errors);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorApiResponse handleResourceNotFoundException(ResourceNotFoundException ex, WebRequest request) {
        return ErrorApiResponse.create(HttpStatus.NOT_FOUND.name(), ex.getMessage());
    }

    @ExceptionHandler(BadRequestException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorApiResponse handleValidationException(BadRequestException ex, WebRequest request) {
        return ErrorApiResponse.create(HttpStatus.BAD_REQUEST.name(), ex.getMessage());
    }

    @ExceptionHandler(DuplicateResourceException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorApiResponse handleDuplicateResourceException(DuplicateResourceException ex, WebRequest request) {
        return ErrorApiResponse.create(HttpStatus.CONFLICT.name(), ex.getMessage());
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ErrorApiResponse handleGlobalException(Exception ex, WebRequest request) {
        log.error("An unhandled error occurred: {}", ex.getMessage(), ex);
        return ErrorApiResponse.create(
                HttpStatus.INTERNAL_SERVER_ERROR.name(),
                "An unexpected error occurred. Please try again later.");
    }
}
