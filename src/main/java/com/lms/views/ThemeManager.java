package com.lms.views;

import javafx.scene.Scene;

/**
 * Theme manager for dark/light theme toggle
 */
public class ThemeManager {
    private static boolean isDarkMode = false;

    /**
     * Toggle between dark and light theme
     * @param scene Scene to apply theme to
     */
    public static void toggleTheme(Scene scene) {
        isDarkMode = !isDarkMode;
        applyTheme(scene);
    }

    /**
     * Apply current theme to scene
     * @param scene Scene to apply theme to
     */
    public static void applyTheme(Scene scene) {
        scene.getStylesheets().clear();
        if (isDarkMode) {
            try {
                scene.getStylesheets().add(ThemeManager.class.getResource("/styles/dark-theme.css").toExternalForm());
            } catch (Exception e) {
                // If CSS file not found, use inline styles
                scene.getRoot().setStyle("-fx-background-color: #1e1e1e;");
            }
        } else {
            try {
                scene.getStylesheets().add(ThemeManager.class.getResource("/styles/light-theme.css").toExternalForm());
            } catch (Exception e) {
                // If CSS file not found, use inline styles
                scene.getRoot().setStyle("-fx-background-color: #f5f5f5;");
            }
        }
    }

    /**
     * Check if dark mode is enabled
     * @return true if dark mode, false otherwise
     */
    public static boolean isDarkMode() {
        return isDarkMode;
    }

    /**
     * Set theme mode
     * @param darkMode true for dark mode, false for light mode
     */
    public static void setDarkMode(boolean darkMode) {
        isDarkMode = darkMode;
    }
}

