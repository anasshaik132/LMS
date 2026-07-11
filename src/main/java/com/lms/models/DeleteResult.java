package com.lms.models;

import java.util.ArrayList;
import java.util.List;

/**
 * Model to hold multi-delete results
 */
public class DeleteResult {
    private int successCount;
    private int failureCount;
    private List<String> errors;
    private List<Integer> deletedBookIds;

    public DeleteResult() {
        this.successCount = 0;
        this.failureCount = 0;
        this.errors = new ArrayList<>();
        this.deletedBookIds = new ArrayList<>();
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

    public void addDeletedBookId(int bookId) {
        this.deletedBookIds.add(bookId);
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

    public List<Integer> getDeletedBookIds() {
        return deletedBookIds;
    }

    public int getTotalCount() {
        return successCount + failureCount;
    }

    public String getSummary() {
        StringBuilder summary = new StringBuilder();
        summary.append("Delete Summary:\n");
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
