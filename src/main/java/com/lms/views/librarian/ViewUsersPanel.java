package com.lms.views.librarian;

import com.lms.controllers.UserController;
import com.lms.models.User;
import com.lms.models.ImportResult;
import com.lms.utils.CSVParser;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.List;

/**
 * Panel for viewing all users
 */
public class ViewUsersPanel extends VBox {
    private TableView<User> userTable;
    private TextField searchField;
    private UserController userController;
    private String loggedInUser;

    public ViewUsersPanel() {
        this("");
    }

    public ViewUsersPanel(String loggedInUser) {
        this.loggedInUser = loggedInUser;
        userController = new UserController();
        setSpacing(10);
        setPadding(new Insets(20));

        Label titleLabel = new Label("View Users");
        titleLabel.getStyleClass().add("label-title");

        // Search field
        HBox searchBox = new HBox(10);
        searchField = new TextField();
        searchField.setPromptText("Search by name, roll no, or email...");
        searchField.setPrefWidth(400);
        Button searchButton = new Button("Search");
        searchButton.setOnAction(e -> searchUsers());
        Button refreshButton = new Button("Refresh");
        refreshButton.setOnAction(e -> loadUsers());
        searchBox.getChildren().addAll(searchField, searchButton, refreshButton);

        // Table
        userTable = new TableView<>();
        setupTable();
        loadUsers();

        // Action buttons
        HBox actionBox = new HBox(10);
        Button importCSVButton = new Button("Import from CSV");
        importCSVButton.getStyleClass().add("button-primary");
        importCSVButton.setOnAction(e -> handleImportCSV());
        actionBox.getChildren().add(importCSVButton);

        getChildren().addAll(titleLabel, searchBox, userTable, actionBox);
    }

    private void setupTable() {
        TableColumn<User, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(50);

        TableColumn<User, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setPrefWidth(150);

        TableColumn<User, String> rollNoCol = new TableColumn<>("Roll No");
        rollNoCol.setCellValueFactory(new PropertyValueFactory<>("rollNo"));
        rollNoCol.setPrefWidth(100);

        TableColumn<User, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));
        emailCol.setPrefWidth(200);

        TableColumn<User, String> mobileCol = new TableColumn<>("Mobile");
        mobileCol.setCellValueFactory(new PropertyValueFactory<>("mobile"));
        mobileCol.setPrefWidth(120);

        TableColumn<User, String> departmentCol = new TableColumn<>("Department");
        departmentCol.setCellValueFactory(new PropertyValueFactory<>("department"));
        departmentCol.setPrefWidth(150);

        TableColumn<User, String> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(new PropertyValueFactory<>("role"));
        roleCol.setPrefWidth(100);

        userTable.getColumns().addAll(idCol, nameCol, rollNoCol, emailCol, mobileCol, departmentCol, roleCol);
        userTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private void loadUsers() {
        List<User> users = userController.getAllUsers();
        ObservableList<User> userList = FXCollections.observableArrayList(users);
        userTable.setItems(userList);
    }

    private void searchUsers() {
        String searchTerm = searchField.getText().trim().toLowerCase();
        if (searchTerm.isEmpty()) {
            loadUsers();
            return;
        }

        List<User> allUsers = userController.getAllUsers();
        ObservableList<User> filteredUsers = FXCollections.observableArrayList();

        for (User user : allUsers) {
            if (user.getName().toLowerCase().contains(searchTerm) ||
                    user.getRollNo().toLowerCase().contains(searchTerm) ||
                    user.getEmail().toLowerCase().contains(searchTerm)) {
                filteredUsers.add(user);
            }
        }

        userTable.setItems(filteredUsers);
    }

    private void handleImportCSV() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select CSV File");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("CSV Files", "*.csv"));

        File selectedFile = fileChooser.showOpenDialog(userTable.getScene().getWindow());
        if (selectedFile == null) {
            return; // User cancelled
        }

        try {
            // Parse CSV
            List<User> users = CSVParser.parseUserCSV(selectedFile);

            if (users.isEmpty()) {
                showError("No valid users found in CSV file!");
                return;
            }

            // Import users
            ImportResult result = userController.addUsersFromCSV(users, loggedInUser);

            // Show result
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Import Complete");
            alert.setHeaderText("CSV Import Summary");
            alert.setContentText(result.getSummary());
            alert.showAndWait();

            // Refresh table
            loadUsers();

        } catch (Exception e) {
            showError("Error importing CSV: " + e.getMessage());
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
