package com.lms.views.student;

import com.lms.controllers.BookController;
import com.lms.models.Book;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

import java.util.List;

/**
 * Panel for students to view available books
 */
public class ViewAvailableBooksPanel extends VBox {
    private TableView<Book> bookTable;
    private TextField searchField;
    private ComboBox<String> genreFilter;
    private BookController bookController;

    public ViewAvailableBooksPanel() {
        bookController = new BookController();
        setSpacing(10);
        setPadding(new Insets(20));

        Label titleLabel = new Label("Available Books");
        titleLabel.getStyleClass().add("label-title");

        // Search and filter
        HBox searchBox = new HBox(10);
        searchField = new TextField();
        searchField.setPromptText("Search by title, author, or genre...");
        searchField.setPrefWidth(300);
        searchField.setOnAction(e -> searchBooks());
        
        genreFilter = new ComboBox<>();
        genreFilter.setPromptText("Filter by Genre");
        genreFilter.setOnAction(e -> filterByGenre());
        loadGenres();
        
        Button searchButton = new Button("Search");
        searchButton.setOnAction(e -> searchBooks());
        Button refreshButton = new Button("Refresh");
        refreshButton.setOnAction(e -> loadBooks());
        searchBox.getChildren().addAll(searchField, genreFilter, searchButton, refreshButton);

        // Table
        bookTable = new TableView<>();
        setupTable();
        loadBooks();

        getChildren().addAll(titleLabel, searchBox, bookTable);
    }

    private void setupTable() {
        TableColumn<Book, String> isbnCol = new TableColumn<>("ISBN");
        isbnCol.setCellValueFactory(new PropertyValueFactory<>("isbn"));
        isbnCol.setPrefWidth(150);

        TableColumn<Book, String> titleCol = new TableColumn<>("Title");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        titleCol.setPrefWidth(250);

        TableColumn<Book, String> authorCol = new TableColumn<>("Author");
        authorCol.setCellValueFactory(new PropertyValueFactory<>("author"));
        authorCol.setPrefWidth(150);

        TableColumn<Book, String> genreCol = new TableColumn<>("Genre");
        genreCol.setCellValueFactory(new PropertyValueFactory<>("genre"));
        genreCol.setPrefWidth(100);

        TableColumn<Book, String> editionCol = new TableColumn<>("Edition");
        editionCol.setCellValueFactory(new PropertyValueFactory<>("edition"));
        editionCol.setPrefWidth(80);

        TableColumn<Book, Integer> availableCol = new TableColumn<>("Available");
        availableCol.setCellValueFactory(new PropertyValueFactory<>("availableQuantity"));
        availableCol.setPrefWidth(100);

        bookTable.getColumns().addAll(isbnCol, titleCol, authorCol, genreCol, editionCol, availableCol);
        bookTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private void loadBooks() {
        List<Book> books = bookController.getAvailableBooks();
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
        // Filter to show only available books
        ObservableList<Book> filteredBooks = FXCollections.observableArrayList();
        for (Book book : books) {
            if (book.getAvailableQuantity() > 0) {
                filteredBooks.add(book);
            }
        }
        bookTable.setItems(filteredBooks);
    }

    private void loadGenres() {
        List<Book> allBooks = bookController.getAllBooks();
        ObservableList<String> genres = FXCollections.observableArrayList();
        genres.add("All Genres");
        for (Book book : allBooks) {
            if (book.getGenre() != null && !genres.contains(book.getGenre())) {
                genres.add(book.getGenre());
            }
        }
        genreFilter.setItems(genres);
        genreFilter.setValue("All Genres");
    }

    private void filterByGenre() {
        String selectedGenre = genreFilter.getValue();
        if (selectedGenre == null || "All Genres".equals(selectedGenre)) {
            loadBooks();
            return;
        }

        List<Book> allBooks = bookController.getAvailableBooks();
        ObservableList<Book> filteredBooks = FXCollections.observableArrayList();
        for (Book book : allBooks) {
            if (selectedGenre.equals(book.getGenre())) {
                filteredBooks.add(book);
            }
        }
        bookTable.setItems(filteredBooks);
    }
}

