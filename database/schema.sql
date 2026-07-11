-- Library Management System Database Schema
-- MySQL Database Script

CREATE DATABASE IF NOT EXISTS library_management;
USE library_management;

-- Users table (Librarians and Students)
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    roll_no VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    mobile VARCHAR(20) NOT NULL,
    password VARCHAR(255) NOT NULL,
    department VARCHAR(100),
    role ENUM('Librarian', 'Student') NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Books table
CREATE TABLE IF NOT EXISTS books (
    id INT AUTO_INCREMENT PRIMARY KEY,
    isbn VARCHAR(50) UNIQUE NOT NULL,
    title VARCHAR(200) NOT NULL,
    author VARCHAR(100) NOT NULL,
    genre VARCHAR(50),
    edition VARCHAR(20),
    price DECIMAL(10, 2),
    pages INT,
    quantity INT NOT NULL DEFAULT 0,
    available_quantity INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Book Issues table
CREATE TABLE IF NOT EXISTS book_issues (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    book_id INT NOT NULL,
    issue_date DATE NOT NULL,
    due_date DATE NOT NULL,
    return_date DATE,
    status ENUM('Issued', 'Returned') DEFAULT 'Issued',
    fine DECIMAL(10, 2) DEFAULT 0.00,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE CASCADE
);

-- Insert default librarian account
-- Password: admin123 (hashed)
INSERT INTO users (name, roll_no, email, mobile, password, department, role) 
VALUES ('Admin Librarian', 'LIB001', 'admin@lms.com', '1234567890', 
        '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 
        'Library', 'Librarian');

-- Sample data (optional - for testing)
-- Insert sample books
INSERT INTO books (isbn, title, author, genre, edition, price, pages, quantity, available_quantity) VALUES
('978-0134685991', 'Effective Java', 'Joshua Bloch', 'Programming', '3rd', 45.99, 416, 5, 5),
('978-0596009205', 'Head First Java', 'Kathy Sierra', 'Programming', '2nd', 39.99, 688, 3, 3),
('978-0132350884', 'Clean Code', 'Robert C. Martin', 'Programming', '1st', 42.99, 464, 4, 4),
('978-0201633610', 'Design Patterns', 'Gang of Four', 'Programming', '1st', 49.99, 395, 2, 2);

