package com.lms.dao;

import com.lms.database.DatabaseConnection;
import com.lms.models.Book;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Book operations
 */
public class BookDAO {
    /**
     * Add a new book
     * 
     * @param book Book object to add
     * @return true if successful, false otherwise
     */
    public boolean addBook(Book book) {
        String sql = "INSERT INTO books (isbn, title, author, genre, edition, price, pages, quantity, available_quantity) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, book.getIsbn());
            stmt.setString(2, book.getTitle());
            stmt.setString(3, book.getAuthor());
            stmt.setString(4, book.getGenre());
            stmt.setString(5, book.getEdition());
            stmt.setDouble(6, book.getPrice());
            stmt.setInt(7, book.getPages());
            stmt.setInt(8, book.getQuantity());
            stmt.setInt(9, book.getQuantity());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error adding book: " + e.getMessage());
            return false;
        }
    }

    /**
     * Get all books
     * 
     * @return List of all books
     */
    public List<Book> getAllBooks() {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT * FROM books ORDER BY title";
        try (Connection conn = DatabaseConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                books.add(mapResultSetToBook(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching books: " + e.getMessage());
        }
        return books;
    }

    /**
     * Get available books (quantity > 0)
     * 
     * @return List of available books
     */
    public List<Book> getAvailableBooks() {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT * FROM books WHERE available_quantity > 0 ORDER BY title";
        try (Connection conn = DatabaseConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                books.add(mapResultSetToBook(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching available books: " + e.getMessage());
        }
        return books;
    }

    /**
     * Get book by ID
     * 
     * @param bookId Book ID
     * @return Book object
     */
    public Book getBookById(int bookId) {
        String sql = "SELECT * FROM books WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, bookId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToBook(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching book: " + e.getMessage());
        }
        return null;
    }

    /**
     * Search books by title, author, or genre
     * 
     * @param searchTerm Search term
     * @return List of matching books
     */
    public List<Book> searchBooks(String searchTerm) {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT * FROM books WHERE title LIKE ? OR author LIKE ? OR genre LIKE ? ORDER BY title";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            String searchPattern = "%" + searchTerm + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            stmt.setString(3, searchPattern);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                books.add(mapResultSetToBook(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error searching books: " + e.getMessage());
        }
        return books;
    }

    /**
     * Update book details
     * 
     * @param book Book object with updated details
     * @return true if successful, false otherwise
     */
    public boolean updateBook(Book book) {
        String sql = "UPDATE books SET isbn = ?, title = ?, author = ?, genre = ?, edition = ?, price = ?, pages = ?, quantity = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, book.getIsbn());
            stmt.setString(2, book.getTitle());
            stmt.setString(3, book.getAuthor());
            stmt.setString(4, book.getGenre());
            stmt.setString(5, book.getEdition());
            stmt.setDouble(6, book.getPrice());
            stmt.setInt(7, book.getPages());
            stmt.setInt(8, book.getQuantity());
            stmt.setInt(9, book.getId());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating book: " + e.getMessage());
            return false;
        }
    }

    /**
     * Delete a book
     * 
     * @param bookId Book ID to delete
     * @return true if successful, false otherwise
     */
    public boolean deleteBook(int bookId) {
        String sql = "DELETE FROM books WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, bookId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting book: " + e.getMessage());
            return false;
        }
    }

    /**
     * Decrease available quantity when book is issued
     * 
     * @param bookId Book ID
     * @return true if successful, false otherwise
     */
    public boolean decreaseQuantity(int bookId) {
        String sql = "UPDATE books SET available_quantity = available_quantity - 1 WHERE id = ? AND available_quantity > 0";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, bookId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error decreasing quantity: " + e.getMessage());
            return false;
        }
    }

    /**
     * Increase available quantity when book is returned
     * 
     * @param bookId Book ID
     * @return true if successful, false otherwise
     */
    public boolean increaseQuantity(int bookId) {
        String sql = "UPDATE books SET available_quantity = available_quantity + 1 WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, bookId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error increasing quantity: " + e.getMessage());
            return false;
        }
    }

    /**
     * Check if ISBN already exists
     * 
     * @param isbn ISBN to check
     * @return true if exists, false otherwise
     */
    public boolean isbnExists(String isbn) {
        String sql = "SELECT COUNT(*) FROM books WHERE isbn = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, isbn);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error checking ISBN: " + e.getMessage());
        }
        return false;
    }

    /**
     * Map ResultSet to Book object
     */
    private Book mapResultSetToBook(ResultSet rs) throws SQLException {
        Book book = new Book();
        book.setId(rs.getInt("id"));
        book.setIsbn(rs.getString("isbn"));
        book.setTitle(rs.getString("title"));
        book.setAuthor(rs.getString("author"));
        book.setGenre(rs.getString("genre"));
        book.setEdition(rs.getString("edition"));
        book.setPrice(rs.getDouble("price"));
        book.setPages(rs.getInt("pages"));
        book.setQuantity(rs.getInt("quantity"));
        book.setAvailableQuantity(rs.getInt("available_quantity"));
        return book;
    }

    /**
     * Add multiple books in batch
     * 
     * @param books List of books to add
     * @return List of successfully added books
     */
    public List<Book> addBookBatch(List<Book> books) {
        List<Book> successfulBooks = new ArrayList<>();
        String sql = "INSERT INTO books (isbn, title, author, genre, edition, price, pages, quantity, available_quantity) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            conn.setAutoCommit(false); // Start transaction

            for (Book book : books) {
                try {
                    stmt.setString(1, book.getIsbn());
                    stmt.setString(2, book.getTitle());
                    stmt.setString(3, book.getAuthor());
                    stmt.setString(4, book.getGenre());
                    stmt.setString(5, book.getEdition());
                    stmt.setDouble(6, book.getPrice());
                    stmt.setInt(7, book.getPages());
                    stmt.setInt(8, book.getQuantity());
                    stmt.setInt(9, book.getQuantity());

                    stmt.addBatch();
                    successfulBooks.add(book);
                } catch (SQLException e) {
                    System.err.println("Error preparing book for batch: " + book.getTitle() + " - " + e.getMessage());
                }
            }

            stmt.executeBatch();
            conn.commit();

        } catch (SQLException e) {
            System.err.println("Error in batch insert: " + e.getMessage());
            successfulBooks.clear(); // Clear on error
        }

        return successfulBooks;
    }

    /**
     * Check if book has active issues (cannot be deleted)
     * 
     * @param bookId Book ID
     * @return true if book is currently issued, false otherwise
     */
    public boolean isBookIssued(int bookId) {
        String sql = "SELECT COUNT(*) FROM book_issues WHERE book_id = ? AND status = 'Issued'";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, bookId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error checking if book is issued: " + e.getMessage());
        }
        return false;
    }
}
