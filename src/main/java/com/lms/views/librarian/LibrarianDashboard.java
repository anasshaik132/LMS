package com.lms.views.librarian;

import com.lms.controllers.AuthController;
import com.lms.models.User;
import com.lms.views.ThemeManager;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

/**
 * Librarian Dashboard with all management features
 */
public class LibrarianDashboard {
    private BorderPane root;
    private User currentUser;
    private Stage primaryStage;
    private TabPane tabPane;

    public LibrarianDashboard(Stage primaryStage, User user) {
        this.primaryStage = primaryStage;
        this.currentUser = user;
        root = new BorderPane();
        createDashboard();
    }

    private void createDashboard() {
        // Top menu bar
        HBox topBar = new HBox(10);
        topBar.setPadding(new Insets(10));
        topBar.setStyle("-fx-background-color: #4CAF50;");

        Label welcomeLabel = new Label("Welcome, " + currentUser.getName() + " (Librarian)");
        welcomeLabel.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");

        Button themeToggle = new Button("Toggle Theme");
        themeToggle.setOnAction(e -> {
            ThemeManager.toggleTheme(primaryStage.getScene());
        });

        Button logoutButton = new Button("Logout");
        logoutButton.getStyleClass().add("button-danger");
        logoutButton.setOnAction(e -> handleLogout());

        HBox.setHgrow(welcomeLabel, Priority.ALWAYS);
        topBar.getChildren().addAll(welcomeLabel, themeToggle, logoutButton);

        // Tab pane for different features
        tabPane = new TabPane();

        // Add User Tab
        Tab addUserTab = new Tab("Add User", new AddUserPanel(currentUser.getRollNo()));
        addUserTab.setClosable(false);

        // Add Book Tab
        Tab addBookTab = new Tab("Add Book", new AddBookPanel(currentUser.getRollNo()));
        addBookTab.setClosable(false);

        // Issue Book Tab
        Tab issueBookTab = new Tab("Issue Book", new IssueBookPanel(currentUser.getRollNo()));
        issueBookTab.setClosable(false);

        // Return Book Tab
        Tab returnBookTab = new Tab("Return Book", new ReturnBookPanel(currentUser.getRollNo()));
        returnBookTab.setClosable(false);

        // View Users Tab
        Tab viewUsersTab = new Tab("View Users", new ViewUsersPanel(currentUser.getRollNo()));
        viewUsersTab.setClosable(false);

        // View Books Tab
        Tab viewBooksTab = new Tab("View Books", new ViewBooksPanel(currentUser.getRollNo()));
        viewBooksTab.setClosable(false);

        // View Issued Books Tab
        Tab viewIssuedTab = new Tab("View Issued Books", new ViewIssuedBooksPanel());
        viewIssuedTab.setClosable(false);

        // View Returned Books Tab
        Tab viewReturnedTab = new Tab("View Returned Books", new ViewReturnedBooksPanel());
        viewReturnedTab.setClosable(false);

        tabPane.getTabs().addAll(addUserTab, addBookTab, issueBookTab, returnBookTab,
                viewUsersTab, viewBooksTab, viewIssuedTab, viewReturnedTab);

        root.setTop(topBar);
        root.setCenter(tabPane);
    }

    private void handleLogout() {
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Logout");
        confirmAlert.setHeaderText("Confirm Logout");
        confirmAlert.setContentText("Are you sure you want to logout?");

        if (confirmAlert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            AuthController authController = new AuthController();
            authController.logout(currentUser);

            // Return to login
            com.lms.views.LoginView loginView = new com.lms.views.LoginView(primaryStage);
            javafx.scene.Scene scene = new javafx.scene.Scene(loginView.getRoot(), 500, 400);
            ThemeManager.applyTheme(scene);
            primaryStage.setTitle("Library Management System - Login");
            primaryStage.setScene(scene);
            primaryStage.setResizable(false);
        }
    }

    public BorderPane getRoot() {
        return root;
    }
}
