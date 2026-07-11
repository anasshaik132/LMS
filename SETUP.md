# Quick Setup Guide

## Prerequisites Checklist

- [ ] Java JDK 8 or higher installed
- [ ] MySQL Server installed and running
- [ ] MySQL JDBC Driver (mysql-connector-java-8.0.xx.jar)
- [ ] JavaFX SDK (if not bundled with JDK)

## Step-by-Step Setup

### 1. Database Setup (5 minutes)

1. **Start MySQL Server**
   ```bash
   # Windows: Start MySQL service from Services
   # Linux/Mac: sudo systemctl start mysql
   ```

2. **Create Database**
   ```bash
   mysql -u root -p < database/schema.sql
   ```
   
   Or manually:
   ```sql
   mysql -u root -p
   source database/schema.sql;
   ```

3. **Verify Database**
   ```sql
   USE library_management;
   SHOW TABLES;
   SELECT * FROM users;
   ```

### 2. Configure Database Connection

Edit `src/main/java/com/lms/database/DatabaseConnection.java`:

```java
private static final String DB_URL = "jdbc:mysql://localhost:3306/library_management";
private static final String DB_USER = "root";
private static final String DB_PASSWORD = "your_mysql_password";
```

### 3. Add Dependencies

#### Option A: Manual (JAR files)
1. Download `mysql-connector-java-8.0.33.jar`
2. Add to project classpath
3. Add JavaFX libraries to classpath

#### Option B: Maven
```bash
mvn clean install
```

### 4. Run Application

#### Using IDE:
- Open project in IntelliJ IDEA or Eclipse
- Set `com.lms.Main` as main class
- Run the application

#### Using Command Line:
```bash
# Compile
javac -cp "mysql-connector-java.jar:javafx/lib/*" src/main/java/com/lms/**/*.java

# Run
java -cp ".:mysql-connector-java.jar:javafx/lib/*" com.lms.Main
```

#### Using Maven:
```bash
mvn javafx:run
```

## Default Login

**Librarian Account:**
- Username: `LIB001` or `admin@lms.com`
- Password: `admin123`
- Role: Librarian

## Troubleshooting

### "ClassNotFoundException: com.mysql.cj.jdbc.Driver"
- **Solution**: Add MySQL JDBC driver to classpath

### "Access denied for user"
- **Solution**: Check MySQL username and password in DatabaseConnection.java

### "Unknown database 'library_management'"
- **Solution**: Run schema.sql to create database

### JavaFX not found
- **Solution**: Add JavaFX SDK to classpath or use Java 8-10 which includes JavaFX

## Testing the Application

1. **Login as Librarian**
   - Use default credentials above
   - You should see the Librarian Dashboard

2. **Add a Student**
   - Go to "Add User" tab
   - Fill in student details
   - Click "Add User"

3. **Add a Book**
   - Go to "Add Book" tab
   - Fill in book details
   - Click "Add Book"

4. **Issue a Book**
   - Go to "Issue Book" tab
   - Select student and book
   - Set dates and click "Issue Book"

5. **Test Student Login**
   - Logout and login with student credentials
   - Browse available books
   - View issued books

## Project Structure

```
LMS/
├── src/main/java/com/lms/
│   ├── Main.java                    # Entry point
│   ├── models/                      # Data models
│   ├── controllers/                 # Business logic
│   ├── dao/                         # Data access objects
│   ├── database/                    # Database connection
│   ├── utils/                       # Utilities
│   └── views/                       # JavaFX UI
│       ├── librarian/              # Librarian panels
│       └── student/                # Student panels
├── src/main/resources/styles/       # CSS themes
├── database/schema.sql              # Database schema
├── pom.xml                          # Maven config
└── README.md                        # Full documentation
```

## Next Steps

1. Change default librarian password
2. Add more books and users
3. Test all features
4. Customize themes if needed

## Support

Refer to README.md for detailed documentation.

