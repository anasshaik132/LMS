package com.lms.views.student;

import com.lms.controllers.BookIssueController;
import com.lms.models.BookIssue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

import java.util.List;

/**
 * Panel for students to view their return history and fines
 */
public class ViewReturnStatusPanel extends VBox {
    private TableView<BookIssue> historyTable;
    private Label totalFineLabel;
    private BookIssueController issueController;
    private int userId;

    public ViewReturnStatusPanel(int userId) {
        this.userId = userId;
        issueController = new BookIssueController();
        setSpacing(10);
        setPadding(new Insets(20));

        Label titleLabel = new Label("Return Status & History");
        titleLabel.getStyleClass().add("label-title");

        // Total fine label
        totalFineLabel = new Label("Total Fine: Rs. 0.00");
        totalFineLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        // Refresh button
        Button refreshButton = new Button("Refresh");
        refreshButton.setOnAction(e -> loadHistory());

        // Table
        historyTable = new TableView<>();
        setupTable();
        loadHistory();

        getChildren().addAll(titleLabel, totalFineLabel, refreshButton, historyTable);
    }

    private void setupTable() {
        TableColumn<BookIssue, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(50);

        TableColumn<BookIssue, String> bookCol = new TableColumn<>("Book Title");
        bookCol.setCellValueFactory(new PropertyValueFactory<>("bookTitle"));
        bookCol.setPrefWidth(250);

        TableColumn<BookIssue, String> issueDateCol = new TableColumn<>("Issue Date");
        issueDateCol.setCellValueFactory(new PropertyValueFactory<>("issueDate"));
        issueDateCol.setPrefWidth(120);

        TableColumn<BookIssue, String> dueDateCol = new TableColumn<>("Due Date");
        dueDateCol.setCellValueFactory(new PropertyValueFactory<>("dueDate"));
        dueDateCol.setPrefWidth(120);

        TableColumn<BookIssue, String> returnDateCol = new TableColumn<>("Return Date");
        returnDateCol.setCellValueFactory(new PropertyValueFactory<>("returnDate"));
        returnDateCol.setPrefWidth(120);

        TableColumn<BookIssue, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(100);

        TableColumn<BookIssue, String> fineCol = new TableColumn<>("Fine (Rs.)");
        fineCol.setCellValueFactory(new PropertyValueFactory<>("fine"));
        fineCol.setPrefWidth(100);

        historyTable.getColumns().addAll(idCol, bookCol, issueDateCol, dueDateCol, returnDateCol, statusCol, fineCol);
        historyTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private void loadHistory() {
        List<BookIssue> issues = issueController.getUserIssues(userId);
        ObservableList<BookIssue> issueList = FXCollections.observableArrayList(issues);
        historyTable.setItems(issueList);

        // Calculate total fine
        double totalFine = 0.0;
        for (BookIssue issue : issues) {
            if (issue.getFine() > 0) {
                totalFine += issue.getFine();
            }
        }
        totalFineLabel.setText("Total Fine: Rs. " + String.format("%.2f", totalFine));
        if (totalFine > 0) {
            totalFineLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: red;");
        } else {
            totalFineLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: green;");
        }
    }
}

