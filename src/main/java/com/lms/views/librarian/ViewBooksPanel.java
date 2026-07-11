package com.lms.views.librarian;

import com.lms.controllers.BookController;
import com.lms.models.Book;
import com.lms.models.ImportResult;
import com.lms.models.DeleteResult;
import com.lms.utils.CSVParser;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.List;

/**
 * Panel for viewing all books with update/delete functionality
 */
public class ViewBooksPanel extends VBox {
    private TableView<Book> bookTable;
    private TextField searchField;
    private ComboBox<String> filterComboBox;
    private BookController bookController;
    private String loggedInUser;

    public ViewBooksPanel() {
        this(""); // Default empty for logged in user
    }

    public ViewBooksPanel(String loggedInUser) {
        this.loggedInUser = loggedInUser;
        bookController = new BookController();
        setSpacing(10);
        setPadding(new Insets(20));

        Label titleLabel = new Label("View Books");
        titleLabel.getStyleClass().add("label-title");

        // Search and filter
        HBox searchBox = new HBox(10);
        searchField = new TextField();
        searchField.setPromptText("Search by title, author, or genre...");
        searchField.setPrefWidth(300);
        searchField.setOnAction(e -> searchBooks());

        filterComboBox = new ComboBox<>();
        filterComboBox.getItems().addAll("All", "Low Stock (< 3)", "Available", "Out of Stock");
        filterComboBox.setValue("All");
        filterComboBox.setOnAction(e -> filterBooks());

        Button searchButton = new Button("Search");
        searchButton.setOnAction(e -> searchBooks());
        Button refreshButton = new Button("Refresh");
        refreshButton.setOnAction(e -> loadBooks());
        searchBox.getChildren().addAll(searchField, filterComboBox, searchButton, refreshButton);

        // Table
        bookTable = new TableView<>();
        bookTable.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        setupTable();
        loadBooks();

        // Action buttons
        HBox actionBox = new HBox(10);

        Button importCSVButton = new Button("Import from CSV");
        importCSVButton.getStyleClass().add("button-primary");
        importCSVButton.setOnAction(e -> handleImportCSV());

        Button updateButton = new Button("Update Book");
        updateButton.setOnAction(e -> handleUpdateBook());

        Button deleteSelectedButton = new Button("Delete Selected");
        deleteSelectedButton.getStyleClass().add("button-danger");
        deleteSelectedButton.setOnAction(e -> handleDeleteMultiple());

        actionBox.getChildren().addAll(importCSVButton, updateButton, deleteSelectedButton);

        getChildren().addAll(titleLabel, searchBox, bookTable, actionBox);
    }

    private void setupTable() {
        TableColumn<Book, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(50);

        TableColumn<Book, String> isbnCol = new TableColumn<>("ISBN");
        isbnCol.setCellValueFactory(new PropertyValueFactory<>("isbn"));
        isbnCol.setPrefWidth(150);

        TableColumn<Book, String> titleCol = new TableColumn<>("Title");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        titleCol.setPrefWidth(200);

        TableColumn<Book, String> authorCol = new TableColumn<>("Author");
        authorCol.setCellValueFactory(new PropertyValueFactory<>("author"));
        authorCol.setPrefWidth(150);

        TableColumn<Book, String> genreCol = new TableColumn<>("Genre");
        genreCol.setCellValueFactory(new PropertyValueFactory<>("genre"));
        genreCol.setPrefWidth(100);

        TableColumn<Book, Integer> quantityCol = new TableColumn<>("Total");
        quantityCol.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        quantityCol.setPrefWidth(70);

        TableColumn<Book, Integer> availableCol = new TableColumn<>("Available");
        availableCol.setCellValueFactory(new PropertyValueFactory<>("availableQuantity"));
        availableCol.setPrefWidth(80);
        availableCol.setCellFactory(column -> new TableCell<Book, Integer>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item.toString());
                    if (item < 3) {
                        setTextFill(Color.RED);
                        setStyle("-fx-font-weight: bold;");
                    } else {
                        setTextFill(Color.BLACK);
                        setStyle("");
                    }
                }
            }
        });

        bookTable.getColumns().addAll(idCol, isbnCol, titleCol, authorCol, genreCol, quantityCol, availableCol);
        bookTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private void loadBooks() {
        List<Book> books = bookController.getAllBooks();
        ObservableList<Book> bookList = FXCollections.observableArrayList(books);
        bookTable.setItems(bookList);
    }

    private void searchBooks() {
        String searchTerm = searchField.getText().trim();
        if (searchTerm.isEmpty()) {
            loadBooks();
            return;
        }

        List<Book> books = bookController.searchBooks(searchTerm);
        ObservableList<Book> bookList = FXCollections.observableArrayList(books);
        bookTable.setItems(bookList);
    }

    private void filterBooks() {
        String filter = filterComboBox.getValue();
        List<Book> allBooks = bookController.getAllBooks();
        ObservableList<Book> filteredBooks = FXCollections.observableArrayList();

        for (Book book : allBooks) {
            switch (filter) {
                case "Low Stock (< 3)":
                    if (book.isLowStock()) {
                        filteredBooks.add(book);
                    }
                    break;
                case "Available":
                    if (book.getAvailableQuantity() > 0) {
                        filteredBooks.add(book);
                    }
                    break;
                case "Out of Stock":
                    if (book.getAvailableQuantity() == 0) {
                        filteredBooks.add(book);
                    }
                    break;
                default:
                    filteredBooks.add(book);
            }
        }

        bookTable.setItems(filteredBooks);
    }

    private void handleUpdateBook() {
        Book selectedBook = bookTable.getSelectionModel().getSelectedItem();
        if (selectedBook == null) {
            showError("Please select a book to update!");
            return;
        }

        // Open update dialog
        UpdateBookDialog dialog = new UpdateBookDialog(selectedBook, loggedInUser);
        dialog.showAndWait();
        loadBooks(); // Refresh table
    }

    private void handleImportCSV() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select CSV File");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("CSV Files", "*.csv"));

        File selectedFile = fileChooser.showOpenDialog(bookTable.getScene().getWindow());
        if (selectedFile == null) {
            return; // User cancelled
        }

        try {
            // Parse CSV
            List<Book> books = CSVParser.parseBookCSV(selectedFile);

            if (books.isEmpty()) {
                showError("No valid books found in CSV file!");
                return;
            }

            // Import books
            ImportResult result = bookController.addBooksFromCSV(books, loggedInUser);

            // Show result
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Import Complete");
            alert.setHeaderText("CSV Import Summary");
            alert.setContentText(result.getSummary());
            alert.showAndWait();

            // Refresh table
            loadBooks();

        } catch (Exception e) {
            showError("Error importing CSV: " + e.getMessage());
        }
    }

    private void handleDeleteMultiple() {
        List<Book> selectedBooks = bookTable.getSelectionModel().getSelectedItems();
        if (selectedBooks == null || selectedBooks.isEmpty()) {
            showError("Please select at least one book to delete!");
            return;
        }

        // Create a copy to avoid concurrent modification
        List<Book> booksToDelete = new java.util.ArrayList<>(selectedBooks);

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirm Delete");
        confirmAlert.setHeaderText("Delete Multiple Books");
        confirmAlert.setContentText("Are you sure you want to delete " + booksToDelete.size() + " book(s)?");

        if (confirmAlert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            DeleteResult result = bookController.deleteMultipleBooks(booksToDelete, loggedInUser);

            // Show result
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Delete Complete");
            alert.setHeaderText("Multi-Delete Summary");
            alert.setContentText(result.getSummary());
            alert.showAndWait();

            // Refresh table
            loadBooks();
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showSuccess(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
