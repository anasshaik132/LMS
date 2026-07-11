package com.lms.dao;

import com.lms.database.DatabaseConnection;
import com.lms.models.BookIssue;
import com.lms.utils.FineCalculator;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Book Issue operations
 */
public class BookIssueDAO {
    private static final int MAX_BOOKS_PER_USER = 3; // Maximum books a user can borrow

    /**
     * Issue a book to a user
     * 
     * @param issue BookIssue object
     * @return true if successful, false otherwise
     */
    public boolean issueBook(BookIssue issue) {
        // Check if user has reached max borrowing limit
        if (getActiveIssuesCount(issue.getUserId()) >= MAX_BOOKS_PER_USER) {
            return false;
        }

        String sql = "INSERT INTO book_issues (user_id, book_id, issue_date, due_date, status) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, issue.getUserId());
            stmt.setInt(2, issue.getBookId());
            stmt.setDate(3, Date.valueOf(issue.getIssueDate()));
            stmt.setDate(4, Date.valueOf(issue.getDueDate()));
            stmt.setString(5, issue.getStatus());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error issuing book: " + e.getMessage());
            return false;
        }
    }

    /**
     * Return a book
     * 
     * @param issueId    Issue ID
     * @param returnDate Return date
     * @return true if successful, false otherwise
     */
    public boolean returnBook(int issueId, LocalDate returnDate) {
        // Get the issue first to calculate fine (avoids nested connection closing
        // issues)
        BookIssue issue = getIssueById(issueId);
        if (issue == null) {
            return false;
        }

        String sql = "UPDATE book_issues SET return_date = ?, status = ?, fine = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            double fine = FineCalculator.calculateFine(issue.getDueDate(), returnDate);
            stmt.setDate(1, Date.valueOf(returnDate));
            stmt.setString(2, "Returned");
            stmt.setDouble(3, fine);
            stmt.setInt(4, issueId);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error returning book: " + e.getMessage());
        }
        return false;
    }

    /**
     * Get all issued books (active and returned)
     * 
     * @return List of all book issues
     */
    public List<BookIssue> getAllIssues() {
        List<BookIssue> issues = new ArrayList<>();
        String sql = "SELECT bi.*, u.name as user_name, b.title as book_title " +
                "FROM book_issues bi " +
                "JOIN users u ON bi.user_id = u.id " +
                "JOIN books b ON bi.book_id = b.id " +
                "ORDER BY bi.issue_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                issues.add(mapResultSetToIssue(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching issues: " + e.getMessage());
        }
        return issues;
    }

    /**
     * Get active (issued) books
     * 
     * @return List of active book issues
     */
    public List<BookIssue> getActiveIssues() {
        List<BookIssue> issues = new ArrayList<>();
        String sql = "SELECT bi.*, u.name as user_name, b.title as book_title " +
                "FROM book_issues bi " +
                "JOIN users u ON bi.user_id = u.id " +
                "JOIN books b ON bi.book_id = b.id " +
                "WHERE bi.status = 'Issued' " +
                "ORDER BY bi.issue_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                issues.add(mapResultSetToIssue(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching active issues: " + e.getMessage());
        }
        return issues;
    }

    /**
     * Get returned books
     * 
     * @return List of returned book issues
     */
    public List<BookIssue> getReturnedBooks() {
        List<BookIssue> issues = new ArrayList<>();
        String sql = "SELECT bi.*, u.name as user_name, b.title as book_title " +
                "FROM book_issues bi " +
                "JOIN users u ON bi.user_id = u.id " +
                "JOIN books b ON bi.book_id = b.id " +
                "WHERE bi.status = 'Returned' " +
                "ORDER BY bi.return_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                issues.add(mapResultSetToIssue(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching returned books: " + e.getMessage());
        }
        return issues;
    }

    /**
     * Get issues for a specific user
     * 
     * @param userId User ID
     * @return List of user's book issues
     */
    public List<BookIssue> getUserIssues(int userId) {
        List<BookIssue> issues = new ArrayList<>();
        String sql = "SELECT bi.*, u.name as user_name, b.title as book_title " +
                "FROM book_issues bi " +
                "JOIN users u ON bi.user_id = u.id " +
                "JOIN books b ON bi.book_id = b.id " +
                "WHERE bi.user_id = ? " +
                "ORDER BY bi.issue_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                issues.add(mapResultSetToIssue(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching user issues: " + e.getMessage());
        }
        return issues;
    }

    /**
     * Get active issues count for a user
     * 
     * @param userId User ID
     * @return Count of active issues
     */
    public int getActiveIssuesCount(int userId) {
        String sql = "SELECT COUNT(*) FROM book_issues WHERE user_id = ? AND status = 'Issued'";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error counting active issues: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Get issue by ID
     * 
     * @param issueId Issue ID
     * @return BookIssue object
     */
    public BookIssue getIssueById(int issueId) {
        String sql = "SELECT bi.*, u.name as user_name, b.title as book_title " +
                "FROM book_issues bi " +
                "JOIN users u ON bi.user_id = u.id " +
                "JOIN books b ON bi.book_id = b.id " +
                "WHERE bi.id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, issueId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToIssue(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching issue: " + e.getMessage());
        }
        return null;
    }

    /**
     * Map ResultSet to BookIssue object
     */
    private BookIssue mapResultSetToIssue(ResultSet rs) throws SQLException {
        BookIssue issue = new BookIssue();
        issue.setId(rs.getInt("id"));
        issue.setUserId(rs.getInt("user_id"));
        issue.setBookId(rs.getInt("book_id"));
        issue.setUserName(rs.getString("user_name"));
        issue.setBookTitle(rs.getString("book_title"));
        Date issueDate = rs.getDate("issue_date");
        if (issueDate != null) {
            issue.setIssueDate(issueDate.toLocalDate());
        }
        Date dueDate = rs.getDate("due_date");
        if (dueDate != null) {
            issue.setDueDate(dueDate.toLocalDate());
        }
        Date returnDate = rs.getDate("return_date");
        if (returnDate != null) {
            issue.setReturnDate(returnDate.toLocalDate());
        }
        issue.setStatus(rs.getString("status"));
        issue.setFine(rs.getDouble("fine"));
        return issue;
    }
}
