package com.lms.views.librarian;

import com.lms.controllers.BookController;
import com.lms.models.Book;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/**
 * Panel for adding new books
 */
public class AddBookPanel extends VBox {
    private TextField isbnField, titleField, authorField, genreField, editionField;
    private TextField priceField, pagesField, quantityField;
    private BookController bookController;

    public AddBookPanel(String loggedInUser) {
        bookController = new BookController();
        setSpacing(15);
        setPadding(new Insets(20));
        setAlignment(Pos.CENTER);

        Label titleLabel = new Label("Add New Book");
        titleLabel.getStyleClass().add("label-title");

        // Form fields
        isbnField = new TextField();
        isbnField.setPromptText("ISBN");
        
        titleField = new TextField();
        titleField.setPromptText("Title");
        
        authorField = new TextField();
        authorField.setPromptText("Author");
        
        genreField = new TextField();
        genreField.setPromptText("Genre");
        
        editionField = new TextField();
        editionField.setPromptText("Edition");
        
        priceField = new TextField();
        priceField.setPromptText("Price");
        
        pagesField = new TextField();
        pagesField.setPromptText("Pages");
        
        quantityField = new TextField();
        quantityField.setPromptText("Quantity");

        // Form grid
        GridPane formGrid = new GridPane();
        formGrid.setHgap(10);
        formGrid.setVgap(10);
        formGrid.setAlignment(Pos.CENTER);

        formGrid.add(new Label("ISBN:"), 0, 0);
        formGrid.add(isbnField, 1, 0);
        formGrid.add(new Label("Title:"), 0, 1);
        formGrid.add(titleField, 1, 1);
        formGrid.add(new Label("Author:"), 0, 2);
        formGrid.add(authorField, 1, 2);
        formGrid.add(new Label("Genre:"), 0, 3);
        formGrid.add(genreField, 1, 3);
        formGrid.add(new Label("Edition:"), 0, 4);
        formGrid.add(editionField, 1, 4);
        formGrid.add(new Label("Price:"), 0, 5);
        formGrid.add(priceField, 1, 5);
        formGrid.add(new Label("Pages:"), 0, 6);
        formGrid.add(pagesField, 1, 6);
        formGrid.add(new Label("Quantity:"), 0, 7);
        formGrid.add(quantityField, 1, 7);

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPrefWidth(120);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPrefWidth(250);
        formGrid.getColumnConstraints().addAll(col1, col2);

        // Buttons
        Button addButton = new Button("Add Book");
        addButton.getStyleClass().add("button-primary");
        addButton.setOnAction(e -> handleAddBook(loggedInUser));

        Button clearButton = new Button("Clear");
        clearButton.setOnAction(e -> clearFields());

        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.getChildren().addAll(addButton, clearButton);

        getChildren().addAll(titleLabel, formGrid, buttonBox);
    }

    private void handleAddBook(String loggedInUser) {
        try {
            if (validateFields()) {
                Book book = new Book(
                    isbnField.getText().trim(),
                    titleField.getText().trim(),
                    authorField.getText().trim(),
                    genreField.getText().trim(),
                    editionField.getText().trim(),
                    Double.parseDouble(priceField.getText().trim()),
                    Integer.parseInt(pagesField.getText().trim()),
                    Integer.parseInt(quantityField.getText().trim())
                );

                boolean success = bookController.addBook(book, loggedInUser);
                if (success) {
                    showSuccess("Book added successfully!");
                    clearFields();
                } else {
                    showError("Failed to add book!");
                }
            }
        } catch (NumberFormatException e) {
            showError("Invalid number format for price, pages, or quantity!");
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (Exception e) {
            showError("Error: " + e.getMessage());
        }
    }

    private boolean validateFields() {
        if (isbnField.getText().trim().isEmpty() ||
            titleField.getText().trim().isEmpty() ||
            authorField.getText().trim().isEmpty() ||
            genreField.getText().trim().isEmpty() ||
            editionField.getText().trim().isEmpty() ||
            priceField.getText().trim().isEmpty() ||
            pagesField.getText().trim().isEmpty() ||
            quantityField.getText().trim().isEmpty()) {
            showError("Please fill in all fields!");
            return false;
        }

        try {
            double price = Double.parseDouble(priceField.getText().trim());
            int pages = Integer.parseInt(pagesField.getText().trim());
            int quantity = Integer.parseInt(quantityField.getText().trim());
            
            if (price < 0 || pages < 0 || quantity < 0) {
                showError("Price, pages, and quantity must be positive!");
                return false;
            }
        } catch (NumberFormatException e) {
            showError("Invalid number format!");
            return false;
        }

        return true;
    }

    private void clearFields() {
        isbnField.clear();
        titleField.clear();
        authorField.clear();
        genreField.clear();
        editionField.clear();
        priceField.clear();
        pagesField.clear();
        quantityField.clear();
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

