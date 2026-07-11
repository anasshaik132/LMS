package com.lms.views.student;

import com.lms.controllers.AuthController;
import com.lms.models.User;
import com.lms.views.ThemeManager;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

/**
 * Student Dashboard with limited features
 */
public class StudentDashboard {
    private BorderPane root;
    private User currentUser;
    private Stage primaryStage;
    private TabPane tabPane;

    public StudentDashboard(Stage primaryStage, User user) {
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
        
        Label welcomeLabel = new Label("Welcome, " + currentUser.getName() + " (Student)");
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
        
        // View Available Books Tab
        Tab viewBooksTab = new Tab("View Available Books", new ViewAvailableBooksPanel());
        viewBooksTab.setClosable(false);
        
        // View My Issued Books Tab
        Tab myIssuedTab = new Tab("My Issued Books", new ViewMyIssuedBooksPanel(currentUser.getId()));
        myIssuedTab.setClosable(false);
        
        // View Return Status Tab
        Tab returnStatusTab = new Tab("Return Status & History", new ViewReturnStatusPanel(currentUser.getId()));
        returnStatusTab.setClosable(false);
        
        tabPane.getTabs().addAll(viewBooksTab, myIssuedTab, returnStatusTab);
        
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

