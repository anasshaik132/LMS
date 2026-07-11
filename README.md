# Library Management System (LMS)

A comprehensive Library Management System built with Java, JavaFX, and MySQL. This system supports role-based access control for Librarians and Students, with a full-featured GUI interface.

## Features

### Common Features
- **Login System**: Secure authentication with role-based access (Librarian/Student)
- **Password Security**: Passwords are hashed using SHA-256 algorithm
- **Dark/Light Theme**: Toggle between dark and light themes
- **Activity Logging**: All actions are logged to `activity_log.txt`

### Librarian Features
- **Add User/Student**: Register new students with complete details
- **Add Books**: Add new books to the library with ISBN, title, author, genre, edition, price, pages, and quantity
- **Issue Books**: Issue books to registered users with issue date and due date
- **Return Books**: Process book returns with automatic fine calculation
- **View Users**: View and search all registered users
- **View Books**: View all books with search and filter options (including low stock warnings)
- **View Issued Books**: View all currently issued books
- **View Returned Books**: View history of returned books with fines
- **Update/Delete Books**: Modify book details or remove books from the system

### Student Features
- **View Available Books**: Browse and search available books by title, author, or genre
- **View My Issued Books**: See currently borrowed books with due dates and days remaining
- **View Return Status**: View history of borrowed books and any fines incurred

### Additional Features
- **Fine Calculation**: Automatic calculation of late fees (Rs. 10 per day after due date)
- **Borrowing Limits**: Maximum of 3 books per user at a time
- **Low Stock Warnings**: Visual indicators for books with less than 3 copies available
- **Search & Filter**: Advanced search and filtering capabilities
- **Input Validation**: Comprehensive validation for all user inputs
- **Error Handling**: User-friendly error messages and confirmation dialogs

## Technology Stack

- **Language**: Java
- **GUI Framework**: JavaFX
- **Database**: MySQL
- **Database Connectivity**: JDBC
- **Architecture**: MVC (Model-View-Controller)

## Prerequisites

Before running the application, ensure you have:

1. **Java Development Kit (JDK)**: Version 8 or higher
2. **MySQL Server**: Version 5.7 or higher
3. **MySQL JDBC Driver**: `mysql-connector-java-8.0.xx.jar` (included in project dependencies)
4. **JavaFX SDK**: For JavaFX applications (if not bundled with JDK)

## Installation & Setup

### 1. Database Setup

1. Start your MySQL server
2. Open MySQL command line or MySQL Workbench
3. Run the SQL script to create the database and tables:

```bash
mysql -u root -p < database/schema.sql
```

Or manually:
```sql
source database/schema.sql
```

The script will:
- Create the `library_management` database
- Create all required tables (users, books, book_issues)
- Insert a default librarian account:
  - **Username**: `LIB001` or `admin@lms.com`
  - **Password**: `admin123`
  - **Role**: Librarian

### 2. Database Configuration

Update the database connection settings in `src/main/java/com/lms/database/DatabaseConnection.java`:

```java
private static final String DB_URL = "jdbc:mysql://localhost:3306/library_management";
private static final String DB_USER = "root";
private static final String DB_PASSWORD = "your_password";
```

### 3. Project Structure

```
LMS/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── lms/
│   │   │           ├── Main.java
│   │   │           ├── models/
│   │   │           ├── controllers/
│   │   │           ├── dao/
│   │   │           ├── database/
│   │   │           ├── utils/
│   │   │           └── views/
│   │   └── resources/
│   │       └── styles/
│   ├── database/
│   │   └── schema.sql
│   └── README.md
```

### 4. Compile and Run

#### Using Command Line:

1. **Compile the project**:
```bash
javac -cp "path/to/mysql-connector-java.jar:path/to/javafx/lib/*" src/main/java/com/lms/**/*.java
```

2. **Run the application**:
```bash
java -cp ".:path/to/mysql-connector-java.jar:path/to/javafx/lib/*" com.lms.Main
```

#### Using IDE (IntelliJ IDEA / Eclipse):

1. **Import the project** into your IDE
2. **Add MySQL JDBC Driver** to project dependencies:
   - Download `mysql-connector-java-8.0.xx.jar`
   - Add it to your project's classpath
3. **Add JavaFX SDK** to project dependencies (if needed)
4. **Run** `Main.java` as the main class

#### Using Maven (if configured):

```bash
mvn clean compile
mvn exec:java -Dexec.mainClass="com.lms.Main"
```

## Default Login Credentials

### Librarian Account
- **Username**: `LIB001` or `admin@lms.com`
- **Password**: `admin123`
- **Role**: Librarian

### Creating Student Accounts
Use the "Add User" feature in the Librarian dashboard to create student accounts.

## Usage Guide

### For Librarians:

1. **Login** with librarian credentials
2. **Add Users**: Navigate to "Add User" tab to register new students
3. **Add Books**: Use "Add Book" tab to add new books to the library
4. **Issue Books**: Select a user and book, set issue and due dates, then click "Issue Book"
5. **Return Books**: Select an issued book, set return date, and click "Return Book" (fine is calculated automatically)
6. **View & Manage**: Use the various view tabs to search, filter, update, or delete records

### For Students:

1. **Login** with student credentials
2. **Browse Books**: View available books and search by title, author, or genre
3. **Check Issued Books**: View currently borrowed books and due dates
4. **View History**: Check return history and any fines

## Fine Calculation

- **Rate**: Rs. 10 per day after the due date
- **Calculation**: Automatically calculated when returning a book
- **Display**: Shown in the return dialog and return history

## Activity Logging

All system activities are logged to `activity_log.txt` in the project root directory. The log includes:
- Timestamp
- User role
- Username
- Action performed
- Additional details

## Troubleshooting

### Database Connection Issues

1. **Check MySQL Server**: Ensure MySQL server is running
2. **Verify Credentials**: Check database URL, username, and password in `DatabaseConnection.java`
3. **Check Database Exists**: Ensure `library_management` database is created
4. **JDBC Driver**: Verify MySQL JDBC driver is in classpath

### JavaFX Issues

1. **Module Path**: If using Java 9+, ensure JavaFX modules are on module path
2. **SDK**: Download JavaFX SDK if not bundled with JDK
3. **Runtime**: Add JavaFX runtime to VM options if needed:
   ```
   --module-path /path/to/javafx/lib --add-modules javafx.controls,javafx.fxml
   ```

### Common Errors

- **ClassNotFoundException**: Add required JAR files to classpath
- **SQLException**: Check database connection and credentials
- **NullPointerException**: Ensure all required fields are filled

## Project Structure Details

### Models (`models/`)
- `User.java`: User model (Librarian/Student)
- `Book.java`: Book model
- `BookIssue.java`: Book issue/return model

### Controllers (`controllers/`)
- `AuthController.java`: Authentication logic
- `UserController.java`: User management
- `BookController.java`: Book management
- `BookIssueController.java`: Issue/return operations

### DAO (`dao/`)
- `UserDAO.java`: User database operations
- `BookDAO.java`: Book database operations
- `BookIssueDAO.java`: Issue/return database operations

### Views (`views/`)
- `LoginView.java`: Login screen
- `ThemeManager.java`: Theme management
- `librarian/`: Librarian dashboard and panels
- `student/`: Student dashboard and panels

### Utils (`utils/`)
- `PasswordHasher.java`: Password hashing utilities
- `Logger.java`: Activity logging
- `FineCalculator.java`: Fine calculation

### Database (`database/`)
- `schema.sql`: Database schema and initial data

## Future Enhancements

Potential features for future versions:
- Export reports to CSV/PDF
- Database backup/restore functionality
- Book request system for students
- Email notifications for due dates
- Advanced reporting and analytics
- Multi-library support

## License

This project is provided as-is for educational purposes.

## Support

For issues or questions, please check:
1. Database connection settings
2. All prerequisites are installed
3. Log files for error details

## Author

Library Management System - JavaFX Implementation

---

**Note**: Make sure to change the default librarian password after first login for security purposes.

