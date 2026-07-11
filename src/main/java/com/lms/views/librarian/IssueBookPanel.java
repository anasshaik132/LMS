package com.lms.views.librarian;

import com.lms.controllers.BookIssueController;
import com.lms.controllers.BookController;
import com.lms.controllers.UserController;
import com.lms.models.Book;
import com.lms.models.User;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.util.List;

/**
 * Panel for issuing books to users
 */
public class IssueBookPanel extends VBox {
    private ComboBox<User> userComboBox;
    private ComboBox<Book> bookComboBox;
    private DatePicker issueDatePicker, dueDatePicker;
    private BookIssueController issueController;
    private BookController bookController;
    private UserController userController;

    private TextField userSearchField;
    private TextField bookSearchField;
    private List<User> allUsers;
    private List<Book> allBooks;

    public IssueBookPanel(String loggedInUser) {
        issueController = new BookIssueController();
        bookController = new BookController();
        userController = new UserController();

        setSpacing(15);
        setPadding(new Insets(20));
        setAlignment(Pos.CENTER);

        Label titleLabel = new Label("Issue Book");
        titleLabel.getStyleClass().add("label-title");

        // User selection
        VBox userBox = new VBox(5);
        userSearchField = new TextField();
        userSearchField.setPromptText("Search User (Name/RollNo)...");
        userSearchField.textProperty().addListener((obs, oldVal, newVal) -> filterUsers(newVal));

        userComboBox = new ComboBox<>();
        userComboBox.setPromptText("Select User");
        userComboBox.setMaxWidth(Double.MAX_VALUE);
        userComboBox.setConverter(new StringConverter<User>() {
            @Override
            public String toString(User user) {
                return user == null ? "" : user.getName() + " (" + user.getRollNo() + ")";
            }

            @Override
            public User fromString(String string) {
                return null;
            }
        });
        userBox.getChildren().addAll(userSearchField, userComboBox);
        loadUsers();

        // Book selection
        VBox bookBox = new VBox(5);
        bookSearchField = new TextField();
        bookSearchField.setPromptText("Search Book (Title/Author)...");
        bookSearchField.textProperty().addListener((obs, oldVal, newVal) -> filterBooks(newVal));

        bookComboBox = new ComboBox<>();
        bookComboBox.setPromptText("Select Book");
        bookComboBox.setMaxWidth(Double.MAX_VALUE);
        bookComboBox.setConverter(new StringConverter<Book>() {
            @Override
            public String toString(Book book) {
                return book == null ? ""
                        : book.getTitle() + " by " + book.getAuthor() + " (Available: " + book.getAvailableQuantity()
                                + ")";
            }

            @Override
            public Book fromString(String string) {
                return null;
            }
        });
        bookBox.getChildren().addAll(bookSearchField, bookComboBox);
        loadAvailableBooks();

        // Date pickers
        issueDatePicker = new DatePicker(LocalDate.now());
        dueDatePicker = new DatePicker(LocalDate.now().plusDays(14)); // Default 14 days

        // Form grid
        GridPane formGrid = new GridPane();
        formGrid.setHgap(10);
        formGrid.setVgap(10);
        formGrid.setAlignment(Pos.CENTER);

        formGrid.add(new Label("User:"), 0, 0);
        formGrid.add(userBox, 1, 0);
        formGrid.add(new Label("Book:"), 0, 1);
        formGrid.add(bookBox, 1, 1);
        formGrid.add(new Label("Issue Date:"), 0, 2);
        formGrid.add(issueDatePicker, 1, 2);
        formGrid.add(new Label("Due Date:"), 0, 3);
        formGrid.add(dueDatePicker, 1, 3);

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPrefWidth(120);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPrefWidth(300);
        formGrid.getColumnConstraints().addAll(col1, col2);

        // Buttons
        Button issueButton = new Button("Issue Book");
        issueButton.getStyleClass().add("button-primary");
        issueButton.setOnAction(e -> handleIssueBook(loggedInUser));

        Button refreshButton = new Button("Refresh");
        refreshButton.setOnAction(e -> {
            userSearchField.clear();
            bookSearchField.clear();
            loadUsers();
            loadAvailableBooks();
        });

        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.getChildren().addAll(issueButton, refreshButton);

        getChildren().addAll(titleLabel, formGrid, buttonBox);
    }

    private void loadUsers() {
        allUsers = userController.getAllUsers();
        userComboBox.setItems(FXCollections.observableArrayList(allUsers));
    }

    private void loadAvailableBooks() {
        allBooks = bookController.getAvailableBooks();
        bookComboBox.setItems(FXCollections.observableArrayList(allBooks));
    }

    private void filterUsers(String query) {
        if (query == null || query.isEmpty()) {
            userComboBox.setItems(FXCollections.observableArrayList(allUsers));
            return;
        }
        String lowerQuery = query.toLowerCase();
        ObservableList<User> filtered = FXCollections.observableArrayList();
        for (User user : allUsers) {
            if (user.getName().toLowerCase().contains(lowerQuery) ||
                    user.getRollNo().toLowerCase().contains(lowerQuery)) {
                filtered.add(user);
            }
        }
        userComboBox.setItems(filtered);
        userComboBox.show();
    }

    private void filterBooks(String query) {
        if (query == null || query.isEmpty()) {
            bookComboBox.setItems(FXCollections.observableArrayList(allBooks));
            return;
        }
        String lowerQuery = query.toLowerCase();
        ObservableList<Book> filtered = FXCollections.observableArrayList();
        for (Book book : allBooks) {
            if (book.getTitle().toLowerCase().contains(lowerQuery) ||
                    book.getAuthor().toLowerCase().contains(lowerQuery)) {
                filtered.add(book);
            }
        }
        bookComboBox.setItems(filtered);
        bookComboBox.show();
    }

    private void handleIssueBook(String loggedInUser) {
        try {
            User selectedUser = userComboBox.getValue();
            Book selectedBook = bookComboBox.getValue();
            LocalDate issueDate = issueDatePicker.getValue();
            LocalDate dueDate = dueDatePicker.getValue();

            if (selectedUser == null || selectedBook == null || issueDate == null || dueDate == null) {
                showError("Please fill in all fields!");
                return;
            }

            if (dueDate.isBefore(issueDate)) {
                showError("Due date must be after issue date!");
                return;
            }

            boolean success = issueController.issueBook(
                    selectedUser.getId(),
                    selectedBook.getId(),
                    issueDate,
                    dueDate,
                    loggedInUser);

            if (success) {
                showSuccess("Book issued successfully!");
                loadAvailableBooks(); // Refresh available books
            } else {
                showError("Failed to issue book!");
            }
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (Exception e) {
            showError("Error: " + e.getMessage());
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
