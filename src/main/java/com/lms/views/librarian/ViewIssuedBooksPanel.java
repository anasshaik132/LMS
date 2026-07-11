package com.lms.views.librarian;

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
 * Panel for viewing issued books
 */
public class ViewIssuedBooksPanel extends VBox {
    private TableView<BookIssue> issueTable;
    private BookIssueController issueController;

    public ViewIssuedBooksPanel() {
        issueController = new BookIssueController();
        setSpacing(10);
        setPadding(new Insets(20));

        Label titleLabel = new Label("View Issued Books");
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

        TableColumn<BookIssue, String> studentCol = new TableColumn<>("Student Name");
        studentCol.setCellValueFactory(new PropertyValueFactory<>("userName"));
        studentCol.setPrefWidth(150);

        TableColumn<BookIssue, String> bookCol = new TableColumn<>("Book Title");
        bookCol.setCellValueFactory(new PropertyValueFactory<>("bookTitle"));
        bookCol.setPrefWidth(200);

        TableColumn<BookIssue, String> issueDateCol = new TableColumn<>("Issue Date");
        issueDateCol.setCellValueFactory(new PropertyValueFactory<>("issueDate"));
        issueDateCol.setPrefWidth(120);

        TableColumn<BookIssue, String> dueDateCol = new TableColumn<>("Due Date");
        dueDateCol.setCellValueFactory(new PropertyValueFactory<>("dueDate"));
        dueDateCol.setPrefWidth(120);

        TableColumn<BookIssue, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(100);

        issueTable.getColumns().addAll(idCol, studentCol, bookCol, issueDateCol, dueDateCol, statusCol);
        issueTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private void loadIssues() {
        List<BookIssue> issues = issueController.getActiveIssues();
        ObservableList<BookIssue> issueList = FXCollections.observableArrayList(issues);
        issueTable.setItems(issueList);
    }
}

