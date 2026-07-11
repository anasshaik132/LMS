package com.lms.controllers;

import com.lms.dao.BookDAO;
import com.lms.models.Book;
import com.lms.utils.Logger;

import java.util.List;

/**
 * Controller for book management operations
 */
public class BookController {
    private BookDAO bookDAO;

    public BookController() {
        this.bookDAO = new BookDAO();
    }

    /**
     * Add a new book
     * 
     * @param book         Book object
     * @param loggedInUser Logged in user identifier
     * @return true if successful, false otherwise
     */
    public boolean addBook(Book book, String loggedInUser) {
        // Validate ISBN uniqueness
        if (bookDAO.isbnExists(book.getIsbn())) {
            throw new IllegalArgumentException("ISBN already exists!");
        }

        boolean success = bookDAO.addBook(book);
        if (success) {
            Logger.log("Librarian", loggedInUser, "Add Book",
                    "Added book: " + book.getTitle() + " (ISBN: " + book.getIsbn() + ")");
        }
        return success;
    }

    /**
     * Get all books
     * 
     * @return List of all books
     */
    public List<Book> getAllBooks() {
        return bookDAO.getAllBooks();
    }

    /**
     * Get available books
     * 
     * @return List of available books
     */
    public List<Book> getAvailableBooks() {
        return bookDAO.getAvailableBooks();
    }

    /**
     * Search books
     * 
     * @param searchTerm Search term
     * @return List of matching books
     */
    public List<Book> searchBooks(String searchTerm) {
        return bookDAO.searchBooks(searchTerm);
    }

    /**
     * Update book details
     * 
     * @param book         Book object with updated details
     * @param loggedInUser Logged in user identifier
     * @return true if successful, false otherwise
     */
    public boolean updateBook(Book book, String loggedInUser) {
        boolean success = bookDAO.updateBook(book);
        if (success) {
            Logger.log("Librarian", loggedInUser, "Update Book",
                    "Updated book: " + book.getTitle() + " (ID: " + book.getId() + ")");
        }
        return success;
    }

    /**
     * Delete a book
     * 
     * @param bookId       Book ID
     * @param loggedInUser Logged in user identifier
     * @return true if successful, false otherwise
     */
    public boolean deleteBook(int bookId, String loggedInUser) {
        Book book = bookDAO.getBookById(bookId);
        boolean success = bookDAO.deleteBook(bookId);
        if (success && book != null) {
            Logger.log("Librarian", loggedInUser, "Delete Book",
                    "Deleted book: " + book.getTitle() + " (ID: " + bookId + ")");
        }
        return success;
    }

    /**
     * Get book by ID
     * 
     * @param bookId Book ID
     * @return Book object
     */
    public Book getBookById(int bookId) {
        return bookDAO.getBookById(bookId);
    }

    /**
     * Add books from CSV file
     * 
     * @param books        List of books from CSV
     * @param loggedInUser Logged in user identifier
     * @return ImportResult with success/failure details
     */
    public com.lms.models.ImportResult addBooksFromCSV(List<Book> books, String loggedInUser) {
        com.lms.models.ImportResult result = new com.lms.models.ImportResult();

        for (Book book : books) {
            try {
                // Check if ISBN already exists
                if (bookDAO.isbnExists(book.getIsbn())) {
                    result.incrementFailure();
                    result.addError("ISBN already exists: " + book.getIsbn() + " (" + book.getTitle() + ")");
                    continue;
                }

                // Add book
                boolean success = bookDAO.addBook(book);
                if (success) {
                    result.incrementSuccess();
                    result.addSuccessfulBook(book);
                    Logger.log("Librarian", loggedInUser, "CSV Import - Add Book",
                            "Added book: " + book.getTitle() + " (ISBN: " + book.getIsbn() + ")");
                } else {
                    result.incrementFailure();
                    result.addError("Failed to add: " + book.getTitle());
                }

            } catch (Exception e) {
                result.incrementFailure();
                result.addError("Error adding " + book.getTitle() + ": " + e.getMessage());
            }
        }

        // Log overall import
        Logger.log("Librarian", loggedInUser, "CSV Import",
                "Imported " + result.getSuccessCount() + " books, " + result.getFailureCount() + " failed");

        return result;
    }

    /**
     * Delete multiple books
     * 
     * @param books        List of books to delete
     * @param loggedInUser Logged in user identifier
     * @return DeleteResult with success/failure details
     */
    public com.lms.models.DeleteResult deleteMultipleBooks(List<Book> books, String loggedInUser) {
        com.lms.models.DeleteResult result = new com.lms.models.DeleteResult();

        for (Book book : books) {
            try {
                // Check if book is currently issued
                if (bookDAO.isBookIssued(book.getId())) {
                    result.incrementFailure();
                    result.addError("Cannot delete (currently issued): " + book.getTitle());
                    continue;
                }

                // Delete book
                boolean success = bookDAO.deleteBook(book.getId());
                if (success) {
                    result.incrementSuccess();
                    result.addDeletedBookId(book.getId());
                    Logger.log("Librarian", loggedInUser, "Multi-Delete Book",
                            "Deleted book: " + book.getTitle() + " (ID: " + book.getId() + ")");
                } else {
                    result.incrementFailure();
                    result.addError("Failed to delete: " + book.getTitle());
                }

            } catch (Exception e) {
                result.incrementFailure();
                result.addError("Error deleting " + book.getTitle() + ": " + e.getMessage());
            }
        }

        // Log overall deletion
        Logger.log("Librarian", loggedInUser, "Multi-Delete",
                "Deleted " + result.getSuccessCount() + " books, " + result.getFailureCount() + " failed");

        return result;
    }
}
