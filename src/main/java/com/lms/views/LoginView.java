package com.lms.views;

import com.lms.controllers.AuthController;
import com.lms.models.User;
import com.lms.views.librarian.LibrarianDashboard;
import com.lms.views.student.StudentDashboard;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

/**
 * Login view for authentication
 */
public class LoginView {
    private VBox root;
    private TextField usernameField;
    private PasswordField passwordField;
    private ComboBox<String> roleComboBox;
    private AuthController authController;

    public LoginView(Stage primaryStage) {
        authController = new AuthController();
        root = new VBox(20);
        root.setPadding(new Insets(40));
        root.setAlignment(Pos.CENTER);
        root.getStyleClass().add("pane");

        // Title
        Label titleLabel = new Label("Library Management System");
        titleLabel.getStyleClass().add("label-title");

        // Username field
        Label usernameLabel = new Label("Username (Roll No / Email):");
        usernameField = new TextField();
        usernameField.setPromptText("Enter username");

        // Password field
        Label passwordLabel = new Label("Password:");
        passwordField = new PasswordField();
        passwordField.setPromptText("Enter password");

        // Role selection
        Label roleLabel = new Label("Role:");
        roleComboBox = new ComboBox<>();
        roleComboBox.getItems().addAll("Librarian", "Student");
        roleComboBox.setValue("Librarian");
        roleComboBox.setPrefWidth(200);

        // Login button
        Button loginButton = new Button("Login");
        loginButton.setPrefWidth(200);
        loginButton.getStyleClass().add("button-primary");
        loginButton.setOnAction(e -> handleLogin(primaryStage));

        // Error label
        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: red;");
        errorLabel.setVisible(false);

        // Layout
        VBox formBox = new VBox(15);
        formBox.setAlignment(Pos.CENTER);
        formBox.getChildren().addAll(
            titleLabel,
            usernameLabel,
            usernameField,
            passwordLabel,
            passwordField,
            roleLabel,
            roleComboBox,
            loginButton,
            errorLabel
        );

        root.getChildren().add(formBox);

        // Enter key to login
        passwordField.setOnAction(e -> handleLogin(primaryStage));
    }

    private void handleLogin(Stage primaryStage) {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        String role = roleComboBox.getValue();

        if (username.isEmpty() || password.isEmpty()) {
            showError("Please fill in all fields!");
            return;
        }

        try {
            User user = authController.login(username, password, role);
            if (user != null) {
                // Navigate to appropriate dashboard
                if ("Librarian".equals(user.getRole())) {
                    LibrarianDashboard dashboard = new LibrarianDashboard(primaryStage, user);
                    Scene scene = new Scene(dashboard.getRoot(), 1200, 700);
                    ThemeManager.applyTheme(scene);
                    primaryStage.setTitle("Library Management System - Librarian Dashboard");
                    primaryStage.setScene(scene);
                    primaryStage.setResizable(true);
                } else {
                    StudentDashboard dashboard = new StudentDashboard(primaryStage, user);
                    Scene scene = new Scene(dashboard.getRoot(), 1000, 600);
                    ThemeManager.applyTheme(scene);
                    primaryStage.setTitle("Library Management System - Student Dashboard");
                    primaryStage.setScene(scene);
                    primaryStage.setResizable(true);
                }
            } else {
                showError("Invalid username, password, or role!");
            }
        } catch (Exception e) {
            showError("Login failed: " + e.getMessage());
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Login Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public VBox getRoot() {
        return root;
    }
}

