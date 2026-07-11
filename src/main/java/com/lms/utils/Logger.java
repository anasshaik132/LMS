package com.lms.utils;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Activity logger for the Library Management System
 */
public class Logger {
    private static final String LOG_FILE = "activity_log.txt";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Log an activity to the log file
     * @param userRole Role of the user performing the action
     * @param username Username of the user
     * @param action Action performed
     * @param details Additional details about the action
     */
    public static void log(String userRole, String username, String action, String details) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(LOG_FILE, true))) {
            String timestamp = LocalDateTime.now().format(DATE_FORMATTER);
            String logEntry = String.format("[%s] [%s] [%s] %s - %s", 
                timestamp, userRole, username, action, details);
            writer.println(logEntry);
        } catch (IOException e) {
            System.err.println("Error writing to log file: " + e.getMessage());
        }
    }

    /**
     * Log a simple activity
     * @param userRole Role of the user
     * @param username Username
     * @param action Action performed
     */
    public static void log(String userRole, String username, String action) {
        log(userRole, username, action, "");
    }
}

