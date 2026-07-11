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
 * Panel for viewing returned books history
 */
public class ViewReturnedBooksPanel extends VBox {
    private TableView<BookIssue> returnTable;
    private BookIssueController issueController;

    public ViewReturnedBooksPanel() {
        issueController = new BookIssueController();
        setSpacing(10);
        setPadding(new Insets(20));

        Label titleLabel = new Label("View Returned Books History");
        titleLabel.getStyleClass().add("label-title");

        // Refresh button
        Button refreshButton = new Button("Refresh");
        refreshButton.setOnAction(e -> loadReturns());

        // Table
        returnTable = new TableView<>();
        setupTable();
        loadReturns();

        getChildren().addAll(titleLabel, refreshButton, returnTable);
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

        TableColumn<BookIssue, String> returnDateCol = new TableColumn<>("Return Date");
        returnDateCol.setCellValueFactory(new PropertyValueFactory<>("returnDate"));
        returnDateCol.setPrefWidth(120);

        TableColumn<BookIssue, String> fineCol = new TableColumn<>("Fine (Rs.)");
        fineCol.setCellValueFactory(new PropertyValueFactory<>("fine"));
        fineCol.setPrefWidth(100);

        returnTable.getColumns().addAll(idCol, studentCol, bookCol, issueDateCol, dueDateCol, returnDateCol, fineCol);
        returnTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private void loadReturns() {
        List<BookIssue> returns = issueController.getReturnedBooks();
        ObservableList<BookIssue> returnList = FXCollections.observableArrayList(returns);
        returnTable.setItems(returnList);
    }
}

