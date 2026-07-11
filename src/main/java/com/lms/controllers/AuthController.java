package com.lms.controllers;

import com.lms.dao.UserDAO;
import com.lms.models.User;
import com.lms.utils.Logger;

/**
 * Controller for authentication operations
 */
public class AuthController {
    private UserDAO userDAO;

    public AuthController() {
        this.userDAO = new UserDAO();
    }

    /**
     * Authenticate user login
     * @param username Username (rollNo or email)
     * @param password Plain text password
     * @param role User role
     * @return User object if authenticated, null otherwise
     */
    public User login(String username, String password, String role) {
        User user = userDAO.authenticate(username, password, role);
        if (user != null) {
            Logger.log(user.getRole(), user.getRollNo(), "Login", "User logged in successfully");
        }
        return user;
    }

    /**
     * Logout user
     * @param user User object
     */
    public void logout(User user) {
        if (user != null) {
            Logger.log(user.getRole(), user.getRollNo(), "Logout", "User logged out");
        }
    }
}

