package chrisimoni.com.librarymanagementfrontend.service;

import chrisimoni.com.librarymanagementfrontend.config.ConfigLoader;
import chrisimoni.com.librarymanagementfrontend.model.ApiErrorResponse;
import chrisimoni.com.librarymanagementfrontend.model.ApiResponse;
import chrisimoni.com.librarymanagementfrontend.model.Book;
import chrisimoni.com.librarymanagementfrontend.model.PageResponse;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class BookService {
    public static final String BASE_URL = ConfigLoader.getProperty("api.book-url", "http://localhost:8085/api/books");
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public BookService() {
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper();

        // Create and configure JavaTimeModule
        JavaTimeModule javaTimeModule = new JavaTimeModule();
        javaTimeModule.addDeserializer(LocalDateTime.class, new JsonDeserializer<LocalDateTime>() {
            @Override
            public LocalDateTime deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
                String value = p.getValueAsString();
                try {
                    // Try parsing with nanosecond precision first
                    return LocalDateTime.parse(value, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                } catch (DateTimeParseException e) {
                    // Fallback to standard ISO format if needed
                    return LocalDateTime.parse(value);
                }
            }
        });

        this.objectMapper.registerModule(javaTimeModule);
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        this.objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    /**
     * Helper to encode parameters for the GET request URL.
     */
    private String encodeParam(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    /**
     * Helper to convert a Book object into a JSON body (since Book is used as RequestDTO).
     */
    private HttpRequest.BodyPublisher bookToJsonBody(Book book) throws IOException {
        String json = objectMapper.writeValueAsString(book);
        return HttpRequest.BodyPublishers.ofString(json);
    }

    /**
     * Helper to parse the generic ApiResponse and extract the data payload.
     */
    private <T> Optional<T> parseResponse(HttpResponse<String> response, Class<T> dataType) throws IOException {
        // Construct JavaType for ApiResponse<T>
        JavaType type = objectMapper.getTypeFactory().constructParametricType(ApiResponse.class, dataType);
        ApiResponse<T> apiResponse = objectMapper.readValue(response.body(), type);

        if (response.statusCode() >= 200 && response.statusCode() < 300) {
            return Optional.ofNullable(apiResponse.getData());
        } else {
            // Log the error message from the ApiResponse for better debugging
            System.err.println("API Error: Status " + response.statusCode() + ", Message: " + apiResponse.getMessage());
            throw new ApiErrorResponse(
                    response.statusCode(),
                    apiResponse.getMessage() != null ? apiResponse.getMessage() : "Unknown API Error"
            );
        }
    }

    // --- CRUD Operations ---
    /**
     * POST /api/books - Add a new book (handles ApiResponse<Book>).
     */
    public Optional<Book> addBook(Book book) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL))
                .header("Content-Type", "application/json")
                .POST(bookToJsonBody(book))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        return parseResponse(response, Book.class);
    }

    /**
     * GET /api/books - Fetch all books (handles ApiResponse<PageResponse>) with filters.
     */
    public List<Book> getAllBooks(String searchText) throws IOException, InterruptedException {
        // Build query string for search/filter parameters
        StringBuilder urlBuilder = new StringBuilder(BASE_URL);
        // Request a large page size to get all data for the UI
        urlBuilder.append("?page=0&size=100");

        if (searchText != null && !searchText.isBlank()) urlBuilder.append("&searchText=").append(encodeParam(searchText));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(urlBuilder.toString()))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        Optional<PageResponse> pageResponseOpt = parseResponse(response, PageResponse.class);

        // Extract the content list from the PageResponse
        return pageResponseOpt.map(PageResponse::getContent).orElseGet(Collections::emptyList);
    }

    /**
     * GET /api/books/{id} - Retrieve a book by its ID (handles ApiResponse<Book>).
     */
    public Optional<Book> getBookById(Long id) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/" + id))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        return parseResponse(response, Book.class);
    }

    /**
     * PUT /api/books/{id} - Update a book (handles ApiResponse<Book>).
     */
    public Optional<Book> updateBook(Book book) throws IOException, InterruptedException {
        if (book.getId() == null) return Optional.empty();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/" + book.getId()))
                .header("Content-Type", "application/json")
                .PUT(bookToJsonBody(book))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        return parseResponse(response, Book.class);
    }

    /**
     * DELETE /api/books/{id} - Delete a book (returns 204 No Content).
     */
    public boolean deleteBook(Long id) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/" + id))
                .DELETE()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        // Backend returns ResponseEntity.noContent().build(), expecting 204
        return response.statusCode() == 204;
    }
}
