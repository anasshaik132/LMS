package com.lms.views.student;

import com.lms.controllers.BookIssueController;
import com.lms.models.BookIssue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Panel for students to view their currently issued books
 */
public class ViewMyIssuedBooksPanel extends VBox {
    private TableView<BookIssue> issueTable;
    private BookIssueController issueController;
    private int userId;

    public ViewMyIssuedBooksPanel(int userId) {
        this.userId = userId;
        issueController = new BookIssueController();
        setSpacing(10);
        setPadding(new Insets(20));

        Label titleLabel = new Label("My Currently Issued Books");
        titleLabel.getStyleClass().add("label-title");

        // Refresh button
        Button refreshButton = new Button("Refresh");
        refreshButton.setOnAction(e -> loadIssues());

        // Table
        issueTable = new TableView<>();
        setupTable();
        loadIssues();

        getChildren().addAll(titleLabel, refreshButton, issueTable);
    }

    private void setupTable() {
        TableColumn<BookIssue, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(50);

        TableColumn<BookIssue, String> bookCol = new TableColumn<>("Book Title");
        bookCol.setCellValueFactory(new PropertyValueFactory<>("bookTitle"));
        bookCol.setPrefWidth(300);

        TableColumn<BookIssue, String> issueDateCol = new TableColumn<>("Issue Date");
        issueDateCol.setCellValueFactory(new PropertyValueFactory<>("issueDate"));
        issueDateCol.setPrefWidth(120);

        TableColumn<BookIssue, String> dueDateCol = new TableColumn<>("Due Date");
        dueDateCol.setCellValueFactory(new PropertyValueFactory<>("dueDate"));
        dueDateCol.setPrefWidth(120);

        TableColumn<BookIssue, String> daysRemainingCol = new TableColumn<>("Days Remaining");
        daysRemainingCol.setCellValueFactory(new PropertyValueFactory<>("dueDate"));
        daysRemainingCol.setCellFactory(column -> new TableCell<BookIssue, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    BookIssue issue = getTableView().getItems().get(getIndex());
                    LocalDate dueDate = issue.getDueDate();
                    LocalDate today = LocalDate.now();
                    long days = java.time.temporal.ChronoUnit.DAYS.between(today, dueDate);
                    
                    if (days < 0) {
                        setText("Overdue by " + Math.abs(days) + " days");
                        setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                    } else if (days == 0) {
                        setText("Due today");
                        setStyle("-fx-text-fill: orange; -fx-font-weight: bold;");
                    } else {
                        setText(String.valueOf(days) + " days");
                        setStyle("-fx-text-fill: green;");
                    }
                }
            }
        });
        daysRemainingCol.setPrefWidth(150);

        TableColumn<BookIssue, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(100);

        issueTable.getColumns().addAll(idCol, bookCol, issueDateCol, dueDateCol, daysRemainingCol, statusCol);
        issueTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private void loadIssues() {
        List<BookIssue> issues = issueController.getUserIssues(userId);
        // Filter to show only active issues
        ObservableList<BookIssue> activeIssues = FXCollections.observableArrayList();
        for (BookIssue issue : issues) {
            if ("Issued".equals(issue.getStatus())) {
                activeIssues.add(issue);
            }
        }
        issueTable.setItems(activeIssues);
    }
}

