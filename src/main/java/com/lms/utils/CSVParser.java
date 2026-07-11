package com.lms.utils;

import com.lms.models.Book;
import com.lms.models.User;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class for parsing CSV files
 */
public class CSVParser {

    /**
     * Parse CSV file and return list of Book objects
     * Expected format: ISBN, Title, Author, Genre, Edition, Price, Pages, Quantity
     * 
     * @param csvFile CSV file to parse
     * @return List of Book objects
     * @throws IOException if file cannot be read
     */
    public static List<Book> parseBookCSV(File csvFile) throws IOException {
        List<Book> books = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(csvFile))) {
            String line;
            int lineNumber = 0;

            while ((line = br.readLine()) != null) {
                lineNumber++;

                // Skip empty lines
                if (line.trim().isEmpty()) {
                    continue;
                }

                // Skip header line if it contains "ISBN" or "Title"
                if (lineNumber == 1 && (line.toLowerCase().contains("isbn") || line.toLowerCase().contains("title"))) {
                    continue;
                }

                try {
                    String[] values = line.split(",");

                    // Validate row
                    if (!validateCSVRow(values)) {
                        errors.add("Line " + lineNumber + ": Invalid format - expected 8 columns");
                        continue;
                    }

                    // Create book from row
                    Book book = createBookFromRow(values);
                    books.add(book);

                } catch (Exception e) {
                    errors.add("Line " + lineNumber + ": " + e.getMessage());
                }
            }
        }

        // If there were errors, throw exception with details
        if (!errors.isEmpty()) {
            StringBuilder errorMsg = new StringBuilder("CSV parsing errors:\n");
            for (String error : errors) {
                errorMsg.append(error).append("\n");
            }
            throw new IOException(errorMsg.toString());
        }

        return books;
    }

    /**
     * Validate CSV row has correct number of columns
     * 
     * @param row CSV row split by comma
     * @return true if valid, false otherwise
     */
    public static boolean validateCSVRow(String[] row) {
        return row.length == 8;
    }

    /**
     * Create Book object from CSV row
     * 
     * @param row CSV row split by comma
     * @return Book object
     * @throws IllegalArgumentException if data is invalid
     */
    public static Book createBookFromRow(String[] row) throws IllegalArgumentException {
        try {
            String isbn = row[0].trim();
            String title = row[1].trim();
            String author = row[2].trim();
            String genre = row[3].trim();
            String edition = row[4].trim();
            double price = Double.parseDouble(row[5].trim());
            int pages = Integer.parseInt(row[6].trim());
            int quantity = Integer.parseInt(row[7].trim());

            // Validate required fields
            if (isbn.isEmpty() || title.isEmpty() || author.isEmpty()) {
                throw new IllegalArgumentException("ISBN, Title, and Author are required");
            }

            if (price < 0 || pages < 0 || quantity < 0) {
                throw new IllegalArgumentException("Price, Pages, and Quantity must be positive");
            }

            return new Book(isbn, title, author, genre, edition, price, pages, quantity);

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid number format for Price, Pages, or Quantity");
        }
    }

    /**
     * Parse CSV file and return list of User objects
     * Expected format: Name, RollNo, Email, Mobile, Department, [Password]
     *
     * 
     * @param csvFile CSV file to parse
     * @return List of User objects
     * @throws IOException if file cannot be read
     */
    public static List<User> parseUserCSV(File csvFile) throws IOException {
        List<User> users = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(csvFile))) {
            String line;
            int lineNumber = 0;

            while ((line = br.readLine()) != null) {
                lineNumber++;

                // Skip empty lines
                if (line.trim().isEmpty()) {
                    continue;
                }

                // Skip header line if it contains "Name" or "RollNo"
                if (lineNumber == 1 && (line.toLowerCase().contains("name") || line.toLowerCase().contains("roll"))) {
                    continue;
                }

                try {
                    String[] values = line.split(",");

                    // Validate row
                    if (values.length < 5 || values.length > 6) {
                        errors.add("Line " + lineNumber + ": Invalid format - expected 5 or 6 columns");
                        continue;
                    }

                    // Create user from row
                    User user = createUserFromRow(values);
                    users.add(user);

                } catch (Exception e) {
                    errors.add("Line " + lineNumber + ": " + e.getMessage());
                }
            }
        }

        // If there were errors, throw exception with details
        if (!errors.isEmpty()) {
            StringBuilder errorMsg = new StringBuilder("CSV parsing errors:\n");
            for (String error : errors) {
                errorMsg.append(error).append("\n");
            }
            throw new IOException(errorMsg.toString());
        }

        return users;
    }

    /**
     * Create User object from CSV row
     * 
     * @param row CSV row split by comma
     * @return User object
     * @throws IllegalArgumentException if data is invalid
     */
    public static User createUserFromRow(String[] row) throws IllegalArgumentException {
        String name = row[0].trim();
        String rollNo = row[1].trim();
        String email = row[2].trim();
        String mobile = row[3].trim();
        String department = row[4].trim();

        if (name.isEmpty() || rollNo.isEmpty() || email.isEmpty()) {
            throw new IllegalArgumentException("Name, RollNo, and Email are required");
        }

        // Default password is RollNo if not provided
        String password = rollNo;
        if (row.length >= 6 && !row[5].trim().isEmpty()) {
            password = row[5].trim();
        }

        return new User(name, rollNo, email, mobile, password, department, "Student");
    }
}
