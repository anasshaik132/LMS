package com.lms.controllers;

import com.lms.dao.BookDAO;
import com.lms.dao.BookIssueDAO;
import com.lms.models.Book;
import com.lms.models.BookIssue;
import com.lms.utils.Logger;

import java.time.LocalDate;
import java.util.List;

/**
 * Controller for book issue and return operations
 */
public class BookIssueController {
    private BookIssueDAO issueDAO;
    private BookDAO bookDAO;

    public BookIssueController() {
        this.issueDAO = new BookIssueDAO();
        this.bookDAO = new BookDAO();
    }

    /**
     * Issue a book to a user
     * @param userId User ID
     * @param bookId Book ID
     * @param issueDate Issue date
     * @param dueDate Due date
     * @param loggedInUser Logged in user identifier
     * @return true if successful, false otherwise
     */
    public boolean issueBook(int userId, int bookId, LocalDate issueDate, LocalDate dueDate, String loggedInUser) {
        // Check if book is available
        Book book = bookDAO.getBookById(bookId);
        if (book == null) {
            throw new IllegalArgumentException("Book not found!");
        }
        if (book.getAvailableQuantity() <= 0) {
            throw new IllegalArgumentException("Book is not available! Quantity is 0.");
        }

        // Check if user has reached max borrowing limit
        if (issueDAO.getActiveIssuesCount(userId) >= 3) {
            throw new IllegalArgumentException("User has reached maximum borrowing limit (3 books)!");
        }

        BookIssue issue = new BookIssue(userId, bookId, issueDate, dueDate);
        boolean success = issueDAO.issueBook(issue);
        
        if (success) {
            // Decrease available quantity
            bookDAO.decreaseQuantity(bookId);
            Logger.log("Librarian", loggedInUser, "Issue Book", 
                "Issued book ID " + bookId + " to user ID " + userId);
        }
        
        return success;
    }

    /**
     * Return a book
     * @param issueId Issue ID
     * @param returnDate Return date
     * @param loggedInUser Logged in user identifier
     * @return true if successful, false otherwise
     */
    public boolean returnBook(int issueId, LocalDate returnDate, String loggedInUser) {
        BookIssue issue = issueDAO.getIssueById(issueId);
        if (issue == null) {
            throw new IllegalArgumentException("Issue not found!");
        }
        if (!"Issued".equals(issue.getStatus())) {
            throw new IllegalArgumentException("Book is already returned!");
        }

        boolean success = issueDAO.returnBook(issueId, returnDate);
        
        if (success) {
            // Increase available quantity
            bookDAO.increaseQuantity(issue.getBookId());
            Logger.log("Librarian", loggedInUser, "Return Book", 
                "Returned book issue ID " + issueId);
        }
        
        return success;
    }

    /**
     * Get all issues
     * @return List of all issues
     */
    public List<BookIssue> getAllIssues() {
        return issueDAO.getAllIssues();
    }

    /**
     * Get active issues
     * @return List of active issues
     */
    public List<BookIssue> getActiveIssues() {
        return issueDAO.getActiveIssues();
    }

    /**
     * Get returned books
     * @return List of returned books
     */
    public List<BookIssue> getReturnedBooks() {
        return issueDAO.getReturnedBooks();
    }

    /**
     * Get user's issues
     * @param userId User ID
     * @return List of user's issues
     */
    public List<BookIssue> getUserIssues(int userId) {
        return issueDAO.getUserIssues(userId);
    }
}

