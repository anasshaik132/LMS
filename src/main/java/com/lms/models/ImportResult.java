package com.lms.models;

import java.util.ArrayList;
import java.util.List;

/**
 * Model to hold CSV import results
 */
public class ImportResult {
    private int successCount;
    private int failureCount;
    private List<String> errors;
    private List<Book> successfulBooks;
    private List<User> successfulUsers;

    public ImportResult() {
        this.successCount = 0;
        this.failureCount = 0;
        this.errors = new ArrayList<>();
        this.successfulBooks = new ArrayList<>();
        this.successfulUsers = new ArrayList<>();
    }

    public void incrementSuccess() {
        this.successCount++;
    }

    public void incrementFailure() {
        this.failureCount++;
    }

    public void addError(String error) {
        this.errors.add(error);
    }

    public void addSuccessfulBook(Book book) {
        this.successfulBooks.add(book);
    }

    public void addSuccessfulUser(User user) {
        this.successfulUsers.add(user);
    }

    public int getSuccessCount() {
        return successCount;
    }

    public int getFailureCount() {
        return failureCount;
    }

    public List<String> getErrors() {
        return errors;
    }

    public List<Book> getSuccessfulBooks() {
        return successfulBooks;
    }

    public List<User> getSuccessfulUsers() {
        return successfulUsers;
    }

    public int getTotalCount() {
        return successCount + failureCount;
    }

    public String getSummary() {
        StringBuilder summary = new StringBuilder();
        summary.append("Import Summary:\n");
        summary.append("Total: ").append(getTotalCount()).append("\n");
        summary.append("Success: ").append(successCount).append("\n");
        summary.append("Failed: ").append(failureCount).append("\n");

        if (!errors.isEmpty()) {
            summary.append("\nErrors:\n");
            for (String error : errors) {
                summary.append("- ").append(error).append("\n");
            }
        }

        return summary.toString();
    }
}
