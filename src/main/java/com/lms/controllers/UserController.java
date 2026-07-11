package com.lms.controllers;

import com.lms.dao.UserDAO;
import com.lms.models.User;
import com.lms.utils.Logger;

import java.util.List;

/**
 * Controller for user management operations
 */
public class UserController {
    private UserDAO userDAO;

    public UserController() {
        this.userDAO = new UserDAO();
    }

    /**
     * Add a new user/student
     * 
     * @param user User object
     * @return true if successful, false otherwise
     */
    public boolean addUser(User user, String loggedInUser) {
        // Validate roll number uniqueness
        if (userDAO.rollNoExists(user.getRollNo())) {
            throw new IllegalArgumentException("Roll number already exists!");
        }

        // Validate email uniqueness
        if (userDAO.emailExists(user.getEmail())) {
            throw new IllegalArgumentException("Email already exists!");
        }

        boolean success = userDAO.addUser(user);
        if (success) {
            Logger.log("Librarian", loggedInUser, "Add User",
                    "Added user: " + user.getName() + " (" + user.getRollNo() + ")");
        }
        return success;
    }

    /**
     * Get all users
     * 
     * @return List of all users
     */
    public List<User> getAllUsers() {
        return userDAO.getAllUsers();
    }

    /**
     * Get user by roll number
     * 
     * @param rollNo Roll number
     * @return User object
     */
    public User getUserByRollNo(String rollNo) {
        return userDAO.getUserByRollNo(rollNo);
    }

    /**
     * Add users from CSV file
     * 
     * @param users        List of users from CSV
     * @param loggedInUser Logged in user identifier
     * @return ImportResult with success/failure details
     */
    public com.lms.models.ImportResult addUsersFromCSV(List<User> users, String loggedInUser) {
        com.lms.models.ImportResult result = new com.lms.models.ImportResult();

        for (User user : users) {
            try {
                // Check if Roll No already exists
                if (userDAO.rollNoExists(user.getRollNo())) {
                    result.incrementFailure();
                    result.addError("Roll No already exists: " + user.getRollNo() + " (" + user.getName() + ")");
                    continue;
                }

                // Check if Email already exists
                if (userDAO.emailExists(user.getEmail())) {
                    result.incrementFailure();
                    result.addError("Email already exists: " + user.getEmail() + " (" + user.getName() + ")");
                    continue;
                }

                // Add user
                boolean success = userDAO.addUser(user);
                if (success) {
                    result.incrementSuccess();
                    result.addSuccessfulUser(user);
                    Logger.log("Librarian", loggedInUser, "CSV Import - Add User",
                            "Added user: " + user.getName() + " (" + user.getRollNo() + ")");
                } else {
                    result.incrementFailure();
                    result.addError("Failed to add: " + user.getName());
                }

            } catch (Exception e) {
                result.incrementFailure();
                result.addError("Error adding " + user.getName() + ": " + e.getMessage());
            }
        }

        // Log overall import
        Logger.log("Librarian", loggedInUser, "CSV Import",
                "Imported " + result.getSuccessCount() + " users, " + result.getFailureCount() + " failed");

        return result;
    }
}
