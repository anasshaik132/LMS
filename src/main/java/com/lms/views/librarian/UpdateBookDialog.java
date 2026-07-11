package com.lms.views.librarian;

import com.lms.controllers.BookController;
import com.lms.models.Book;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Dialog for updating book details
 */
public class UpdateBookDialog extends Dialog<Boolean> {
    private TextField isbnField, titleField, authorField, genreField, editionField;
    private TextField priceField, pagesField, quantityField;
    private BookController bookController;
    private Book book;

    public UpdateBookDialog(Book book, String loggedInUser) {
        this.book = book;
        this.bookController = new BookController();
        
        setTitle("Update Book");
        setHeaderText("Update Book Details");
        initModality(Modality.APPLICATION_MODAL);

        VBox content = new VBox(15);
        content.setPadding(new Insets(20));
        content.setAlignment(Pos.CENTER);

        // Form fields
        isbnField = new TextField(book.getIsbn());
        titleField = new TextField(book.getTitle());
        authorField = new TextField(book.getAuthor());
        genreField = new TextField(book.getGenre());
        editionField = new TextField(book.getEdition());
        priceField = new TextField(String.valueOf(book.getPrice()));
        pagesField = new TextField(String.valueOf(book.getPages()));
        quantityField = new TextField(String.valueOf(book.getQuantity()));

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
        col1.setPrefWidth(100);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPrefWidth(250);
        formGrid.getColumnConstraints().addAll(col1, col2);

        ButtonType updateButtonType = new ButtonType("Update", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButtonType = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
        getDialogPane().getButtonTypes().addAll(updateButtonType, cancelButtonType);

        Button updateButton = (Button) getDialogPane().lookupButton(updateButtonType);
        updateButton.setOnAction(e -> {
            if (validateAndUpdate(loggedInUser)) {
                setResult(true);
                close();
            }
        });

        content.getChildren().add(formGrid);
        getDialogPane().setContent(content);
    }

    private boolean validateAndUpdate(String loggedInUser) {
        try {
            if (isbnField.getText().trim().isEmpty() ||
                titleField.getText().trim().isEmpty() ||
                authorField.getText().trim().isEmpty()) {
                showError("Please fill in required fields!");
                return false;
            }

            book.setIsbn(isbnField.getText().trim());
            book.setTitle(titleField.getText().trim());
            book.setAuthor(authorField.getText().trim());
            book.setGenre(genreField.getText().trim());
            book.setEdition(editionField.getText().trim());
            book.setPrice(Double.parseDouble(priceField.getText().trim()));
            book.setPages(Integer.parseInt(pagesField.getText().trim()));
            book.setQuantity(Integer.parseInt(quantityField.getText().trim()));

            boolean success = bookController.updateBook(book, loggedInUser);
            if (success) {
                showSuccess("Book updated successfully!");
                return true;
            } else {
                showError("Failed to update book!");
                return false;
            }
        } catch (NumberFormatException e) {
            showError("Invalid number format!");
            return false;
        } catch (Exception e) {
            showError("Error: " + e.getMessage());
            return false;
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

