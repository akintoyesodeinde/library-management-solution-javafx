package chrisimoni.com.librarymanagementfrontend.controller;

import chrisimoni.com.librarymanagementfrontend.model.ApiErrorResponse;
import chrisimoni.com.librarymanagementfrontend.model.Book;
import chrisimoni.com.librarymanagementfrontend.service.BookService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class LibraryController {
    // FXML Table Components
    @FXML private TableView<Book> bookTable;
    @FXML private TableColumn<Book, Long> idColumn;
    @FXML private TableColumn<Book, String> titleColumn;
    @FXML private TableColumn<Book, String> authorColumn;
    @FXML private TableColumn<Book, String> isbnColumn;
    @FXML private TableColumn<Book, LocalDateTime> publishedDateColumn;

    // FXML Form Components
    @FXML private TextField idField;
    @FXML private TextField titleField;
    @FXML private TextField authorField;
    @FXML private TextField isbnField;
    @FXML private DatePicker publishedDateField;
    @FXML private TextField searchField;

    private final BookService bookService = new BookService();
    // Observable list directly bound to the TableView
    private final ObservableList<Book> bookList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Setup TableView column bindings
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        authorColumn.setCellValueFactory(new PropertyValueFactory<>("author"));
        isbnColumn.setCellValueFactory(new PropertyValueFactory<>("isbn"));
        publishedDateColumn.setCellValueFactory(new PropertyValueFactory<>("publishedDate"));

        bookTable.setItems(bookList);

        // Add listener to populate form when a book is selected
        bookTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> populateForm(newValue));

        // Load initial data
        loadBooks(null);
    }

    /**
     * Helper to show a custom error/success message.
     */
    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Populates the form fields with the details of the selected book.
     */
    private void populateForm(Book book) {
        if (book != null) {
            idField.setText(String.valueOf(book.getId()));
            titleField.setText(book.getTitle());
            authorField.setText(book.getAuthor());
            isbnField.setText(book.getIsbn());
            publishedDateField.setValue(book.getPublishedDate());
        } else {
            clearForm();
        }
    }

    /**
     * Clears all input fields and table selection.
     */
    @FXML
    public void clearForm() {
        idField.clear();
        titleField.clear();
        authorField.clear();
        isbnField.clear();
        publishedDateField.setValue(null);
        bookTable.getSelectionModel().clearSelection();
    }

    /**
     * Retrieves data from the form fields and performs basic validation.
     */
    private Optional<Book> getBookFromForm() {
        String title = titleField.getText();
        String author = authorField.getText();
        String isbn = isbnField.getText();
        LocalDate publishedDate = publishedDateField.getValue();

        if (title.isBlank() || author.isBlank() || isbn.isBlank() || publishedDate == null) {
            showAlert("Validation Error", "All fields (Title, Author, ISBN, PublishedDate) must be filled out.", Alert.AlertType.WARNING);
            return Optional.empty();
        }

        // Future Date Check
        if (publishedDate.isAfter(LocalDate.now())) {
            showAlert("Validation Error", "The published date cannot be in the future. Please select a valid date.", Alert.AlertType.WARNING);
            return Optional.empty();
        }

        Long id = idField.getText().isEmpty() ? null : Long.valueOf(idField.getText());

        Book book = new Book(title, author, isbn, publishedDate);
        book.setId(id);
        return Optional.of(book);
    }

    // --- Core Action Methods ---

    /**
     * Fetches books from the backend using the search filter.
     */
    @FXML
    private void loadBooks(String searchText) {
        new Thread(() -> {
            try {
                // Pass the filter text for title, author and isbn search parameters
                List<Book> books = bookService.getAllBooks(searchText);

                // UI update on JavaFX Application Thread
                Platform.runLater(() -> {
                    bookList.setAll(books);
                });

            } catch (IOException | InterruptedException e) {
                System.err.println("API call failed: " + e.getMessage());
                Platform.runLater(() -> showAlert("Connection Error", "Failed to connect to the Spring Boot backend or API error occurred. Ensure it is running on " + BookService.BASE_URL, Alert.AlertType.ERROR));
            }
        }).start();
    }

    @FXML
    private void handleRefresh() {
        // Clear search field on explicit refresh
        searchField.clear();
        loadBooks(null);
    }

    @FXML
    private void handleAddBook() {
        getBookFromForm().ifPresent(newBook -> {
            if (newBook.getId() != null) {
                showAlert("Action Error", "Clear the form before adding a new book.", Alert.AlertType.WARNING);
                return;
            }

            new Thread(() -> {
                try {
                    Optional<Book> addedBook = bookService.addBook(newBook);
                    Platform.runLater(() -> {
                        addedBook.ifPresent(book -> {
                            bookList.add(book);
                            clearForm();
                            showAlert("Success", "Book added successfully!", Alert.AlertType.INFORMATION);
                        });
                        if (addedBook.isEmpty()) {
                            showAlert("API Error", "Failed to add book. Server reported an error.", Alert.AlertType.ERROR);
                        }
                    });
                } catch (ApiErrorResponse apiException) {
                    Platform.runLater(() -> {
                        // Display the message received directly from the backend
                        String errorTitle = "Book Add Failed (Status: " + apiException.getStatusCode() + ")";
                        showAlert(errorTitle, apiException.getApiMessage(), Alert.AlertType.ERROR);
                    });
                } catch (IOException | InterruptedException e) {
                    Platform.runLater(() -> showAlert("API Error", "Failed to add book to the server.", Alert.AlertType.ERROR));
                }
            }).start();
        });
    }

    @FXML
    private void handleUpdateBook() {
        getBookFromForm().ifPresent(updatedBook -> {
            if (updatedBook.getId() == null) {
                showAlert("Action Error", "Select a book from the table to update.", Alert.AlertType.WARNING);
                return;
            }

            new Thread(() -> {
                try {
                    Optional<Book> resultBook = bookService.updateBook(updatedBook);
                    Platform.runLater(() -> {
                        if (resultBook.isPresent()) {
                            // Find the old book object and update it in the list (maintaining list order)
                            Book bookToUpdate = bookList.stream()
                                    .filter(b -> b.getId().equals(updatedBook.getId()))
                                    .findFirst()
                                    .orElse(null);

                            if (bookToUpdate != null) {
                                // Update model with potentially server-modified data
                                bookToUpdate.setTitle(resultBook.get().getTitle());
                                bookToUpdate.setAuthor(resultBook.get().getAuthor());
                                bookToUpdate.setIsbn(resultBook.get().getIsbn());
                                bookToUpdate.setPublishedDate(resultBook.get().getPublishedDate());
                                //bookToUpdate.setUpdatedDate(resultBook.get().getUpdatedDate());
                                bookTable.refresh(); // Force TableView refresh
                            }
                            clearForm();
                            showAlert("Success", "Book updated successfully!", Alert.AlertType.INFORMATION);
                        } else {
                            showAlert("Update Failed", "Could not update book on the server.", Alert.AlertType.ERROR);
                        }
                    });
                } catch (IOException | InterruptedException e) {
                    Platform.runLater(() -> showAlert("API Error", "Failed to update book.", Alert.AlertType.ERROR));
                }
            }).start();
        });
    }

    @FXML
    private void handleDeleteBook() {
        Book selectedBook = bookTable.getSelectionModel().getSelectedItem();
        if (selectedBook == null) {
            showAlert("Selection Error", "Please select a book to delete.", Alert.AlertType.WARNING);
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to permanently delete '" + selectedBook.getTitle() + "'?", ButtonType.YES, ButtonType.NO);
        confirmation.setHeaderText("Confirm Deletion");
        confirmation.showAndWait();

        if (confirmation.getResult() == ButtonType.YES) {
            new Thread(() -> {
                try {
                    if (bookService.deleteBook(selectedBook.getId())) {
                        Platform.runLater(() -> {
                            bookList.remove(selectedBook);
                            clearForm();
                            showAlert("Success", "Book deleted successfully!", Alert.AlertType.INFORMATION);
                        });
                    } else {
                        Platform.runLater(() -> showAlert("Delete Failed", "Could not delete book on the server.", Alert.AlertType.ERROR));
                    }
                } catch (IOException | InterruptedException e) {
                    Platform.runLater(() -> showAlert("API Error", "Failed to delete book.", Alert.AlertType.ERROR));
                }
            }).start();
        }
    }

    @FXML
    private void handleFilterBooks() {
        String searchText = searchField.getText() != null ? searchField.getText().trim() : "";

        // 2. If searchText is null, empty, or just spaces, don't load books
        if (searchText.isEmpty()) {
            return;
        }

        loadBooks(searchText);
    }
}
