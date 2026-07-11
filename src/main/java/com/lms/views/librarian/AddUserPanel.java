package com.lms.views.librarian;

import com.lms.controllers.UserController;
import com.lms.models.User;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/**
 * Panel for adding new users/students
 */
public class AddUserPanel extends VBox {
    private TextField nameField, rollNoField, emailField, mobileField, passwordField, departmentField;
    private UserController userController;

    public AddUserPanel(String loggedInUser) {
        userController = new UserController();
        setSpacing(15);
        setPadding(new Insets(20));
        setAlignment(Pos.CENTER);

        Label titleLabel = new Label("Add New User/Student");
        titleLabel.getStyleClass().add("label-title");

        // Form fields
        nameField = new TextField();
        nameField.setPromptText("Full Name");
        
        rollNoField = new TextField();
        rollNoField.setPromptText("Roll Number");
        
        emailField = new TextField();
        emailField.setPromptText("Email");
        
        mobileField = new TextField();
        mobileField.setPromptText("Mobile Number");
        
        passwordField = new TextField();
        passwordField.setPromptText("Password");
        
        departmentField = new TextField();
        departmentField.setPromptText("Department");

        // Form grid
        GridPane formGrid = new GridPane();
        formGrid.setHgap(10);
        formGrid.setVgap(10);
        formGrid.setAlignment(Pos.CENTER);

        formGrid.add(new Label("Name:"), 0, 0);
        formGrid.add(nameField, 1, 0);
        formGrid.add(new Label("Roll No:"), 0, 1);
        formGrid.add(rollNoField, 1, 1);
        formGrid.add(new Label("Email:"), 0, 2);
        formGrid.add(emailField, 1, 2);
        formGrid.add(new Label("Mobile:"), 0, 3);
        formGrid.add(mobileField, 1, 3);
        formGrid.add(new Label("Password:"), 0, 4);
        formGrid.add(passwordField, 1, 4);
        formGrid.add(new Label("Department:"), 0, 5);
        formGrid.add(departmentField, 1, 5);

        // Set column widths
        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPrefWidth(120);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPrefWidth(250);
        formGrid.getColumnConstraints().addAll(col1, col2);

        // Buttons
        Button addButton = new Button("Add User");
        addButton.getStyleClass().add("button-primary");
        addButton.setOnAction(e -> handleAddUser(loggedInUser));

        Button clearButton = new Button("Clear");
        clearButton.setOnAction(e -> clearFields());

        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.getChildren().addAll(addButton, clearButton);

        getChildren().addAll(titleLabel, formGrid, buttonBox);
    }

    private void handleAddUser(String loggedInUser) {
        try {
            if (validateFields()) {
                User user = new User(
                    nameField.getText().trim(),
                    rollNoField.getText().trim(),
                    emailField.getText().trim(),
                    mobileField.getText().trim(),
                    passwordField.getText(),
                    departmentField.getText().trim(),
                    "Student"
                );

                boolean success = userController.addUser(user, loggedInUser);
                if (success) {
                    showSuccess("User added successfully!");
                    clearFields();
                } else {
                    showError("Failed to add user!");
                }
            }
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (Exception e) {
            showError("Error: " + e.getMessage());
        }
    }

    private boolean validateFields() {
        if (nameField.getText().trim().isEmpty() ||
            rollNoField.getText().trim().isEmpty() ||
            emailField.getText().trim().isEmpty() ||
            mobileField.getText().trim().isEmpty() ||
            passwordField.getText().isEmpty() ||
            departmentField.getText().trim().isEmpty()) {
            showError("Please fill in all fields!");
            return false;
        }

        // Email validation
        if (!emailField.getText().trim().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            showError("Invalid email format!");
            return false;
        }

        return true;
    }

    private void clearFields() {
        nameField.clear();
        rollNoField.clear();
        emailField.clear();
        mobileField.clear();
        passwordField.clear();
        departmentField.clear();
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

