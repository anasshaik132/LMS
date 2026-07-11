package com.lms.views.librarian;

import com.lms.controllers.BookIssueController;
import com.lms.models.BookIssue;
import com.lms.utils.FineCalculator;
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
 * Panel for returning books
 */
public class ReturnBookPanel extends VBox {
    private ComboBox<BookIssue> issueComboBox;
    private DatePicker returnDatePicker;
    private Label fineLabel;
    private BookIssueController issueController;

    private TextField searchField;
    private List<BookIssue> allIssues;

    public ReturnBookPanel(String loggedInUser) {
        issueController = new BookIssueController();

        setSpacing(15);
        setPadding(new Insets(20));
        setAlignment(Pos.CENTER);

        Label titleLabel = new Label("Return Book");
        titleLabel.getStyleClass().add("label-title");

        // Issue selection
        VBox issueBox = new VBox(5);
        searchField = new TextField();
        searchField.setPromptText("Search (Book/User)...");
        searchField.textProperty().addListener((obs, oldVal, newVal) -> filterIssues(newVal));

        issueComboBox = new ComboBox<>();
        issueComboBox.setPromptText("Select Issued Book");
        issueComboBox.setMaxWidth(Double.MAX_VALUE);
        issueComboBox.setConverter(new StringConverter<BookIssue>() {
            @Override
            public String toString(BookIssue issue) {
                return issue == null ? ""
                        : issue.getBookTitle() + " - " + issue.getUserName() +
                                " (Due: " + issue.getDueDate() + ")";
            }

            @Override
            public BookIssue fromString(String string) {
                return null;
            }
        });
        issueComboBox.setOnAction(e -> calculateFine());
        issueBox.getChildren().addAll(searchField, issueComboBox);
        loadActiveIssues();

        // Return date picker
        returnDatePicker = new DatePicker(LocalDate.now());
        returnDatePicker.setOnAction(e -> calculateFine());

        // Fine label
        fineLabel = new Label("Fine: Rs. 0.00");
        fineLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        // Form grid
        GridPane formGrid = new GridPane();
        formGrid.setHgap(10);
        formGrid.setVgap(10);
        formGrid.setAlignment(Pos.CENTER);

        formGrid.add(new Label("Issued Book:"), 0, 0);
        formGrid.add(issueBox, 1, 0);
        formGrid.add(new Label("Return Date:"), 0, 1);
        formGrid.add(returnDatePicker, 1, 1);
        formGrid.add(fineLabel, 0, 2, 2, 1);

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPrefWidth(120);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPrefWidth(300);
        formGrid.getColumnConstraints().addAll(col1, col2);

        // Buttons
        Button returnButton = new Button("Return Book");
        returnButton.getStyleClass().add("button-primary");
        returnButton.setOnAction(e -> handleReturnBook(loggedInUser));

        Button refreshButton = new Button("Refresh");
        refreshButton.setOnAction(e -> {
            searchField.clear();
            loadActiveIssues();
        });

        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.getChildren().addAll(returnButton, refreshButton);

        getChildren().addAll(titleLabel, formGrid, buttonBox);
    }

    private void loadActiveIssues() {
        allIssues = issueController.getActiveIssues();
        issueComboBox.setItems(FXCollections.observableArrayList(allIssues));
    }

    private void filterIssues(String query) {
        if (query == null || query.isEmpty()) {
            issueComboBox.setItems(FXCollections.observableArrayList(allIssues));
            return;
        }
        String lowerQuery = query.toLowerCase();
        ObservableList<BookIssue> filtered = FXCollections.observableArrayList();
        for (BookIssue issue : allIssues) {
            if (issue.getBookTitle().toLowerCase().contains(lowerQuery) ||
                    issue.getUserName().toLowerCase().contains(lowerQuery)) {
                filtered.add(issue);
            }
        }
        issueComboBox.setItems(filtered);
        issueComboBox.show();
    }

    private void calculateFine() {
        BookIssue issue = issueComboBox.getValue();
        LocalDate returnDate = returnDatePicker.getValue();

        if (issue != null && returnDate != null) {
            double fine = FineCalculator.calculateFine(issue.getDueDate(), returnDate);
            fineLabel.setText("Fine: Rs. " + String.format("%.2f", fine));
            if (fine > 0) {
                fineLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: red;");
            } else {
                fineLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: green;");
            }
        }
    }

    private void handleReturnBook(String loggedInUser) {
        try {
            BookIssue selectedIssue = issueComboBox.getValue();
            LocalDate returnDate = returnDatePicker.getValue();

            if (selectedIssue == null || returnDate == null) {
                showError("Please select an issued book and return date!");
                return;
            }

            Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
            confirmAlert.setTitle("Confirm Return");
            confirmAlert.setHeaderText("Return Book");
            double fine = FineCalculator.calculateFine(selectedIssue.getDueDate(), returnDate);
            confirmAlert.setContentText("Return this book?\nFine: Rs. " + String.format("%.2f", fine));

            if (confirmAlert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                boolean success = issueController.returnBook(selectedIssue.getId(), returnDate, loggedInUser);
                if (success) {
                    showSuccess("Book returned successfully!");
                    loadActiveIssues();
                    fineLabel.setText("Fine: Rs. 0.00");
                } else {
                    showError("Failed to return book!");
                }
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
